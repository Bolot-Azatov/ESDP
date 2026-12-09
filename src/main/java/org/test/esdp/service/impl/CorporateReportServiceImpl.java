package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.context.support.MessageSourceAccessor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CorporateCompanyView;
import org.test.esdp.dto.CorporateEmployeeRow;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.CorporateReportService;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class CorporateReportServiceImpl implements CorporateReportService {

    private static final String FORMULA_PREFIXES = "=+-@";

    private final EnrollmentRepository enrollmentRepository;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final MessageSourceAccessor messages;

    @Override
    @Transactional(readOnly = true)
    public List<CorporateCompanyView> getCompanies() {
        Map<Long, CourseStructure> structures = new HashMap<>();
        Map<String, Set<Long>> studentsByCompany = new LinkedHashMap<>();
        Map<String, List<Integer>> percentsByCompany = new LinkedHashMap<>();

        for (Enrollment enrollment : enrollmentRepository.findCorporateWithDetails()) {
            String company = enrollment.getCompany().getName();
            if (!studentsByCompany.containsKey(company)) {
                studentsByCompany.put(company, new HashSet<>());
                percentsByCompany.put(company, new ArrayList<>());
            }
            studentsByCompany.get(company).add(enrollment.getUser().getId());
            percentsByCompany.get(company).add(percentOf(enrollment, structures));
        }

        List<CorporateCompanyView> companies = new ArrayList<>();
        for (String company : studentsByCompany.keySet()) {
            List<Integer> percents = percentsByCompany.get(company);
            int sum = 0;
            for (Integer percent : percents) {
                sum += percent;
            }
            companies.add(new CorporateCompanyView(company, studentsByCompany.get(company).size(), sum / percents.size()));
        }
        return companies;
    }

    @Override
    @Transactional(readOnly = true)
    public List<CorporateEmployeeRow> getEmployees(String companyName) {
        Map<Long, CourseStructure> structures = new HashMap<>();
        List<CorporateEmployeeRow> rows = new ArrayList<>();

        for (Enrollment enrollment : enrollmentRepository.findCorporateByCompany(companyName)) {
            User user = enrollment.getUser();
            ModuleItem lastItem = enrollment.getLastOpenedItem();
            rows.add(new CorporateEmployeeRow(
                    user.getFirstName() + " " + user.getLastName(),
                    user.getEmail(),
                    enrollment.getCourse().getTitle(),
                    percentOf(enrollment, structures),
                    lastItem != null ? lastItem.getTitle() : null,
                    enrollment.getAccessEndDate(),
                    enrollment.getStatus()
            ));
        }
        return rows;
    }

    @Override
    public String toCsv(List<CorporateEmployeeRow> rows) {
        StringBuilder csv = new StringBuilder();
        csv.append(line(
                messages.getMessage("admin.corporateReport.col.employee"),
                messages.getMessage("admin.corporateReport.col.email"),
                messages.getMessage("admin.corporateReport.col.course"),
                messages.getMessage("admin.corporateReport.col.progress"),
                messages.getMessage("admin.corporateReport.col.lastLesson"),
                messages.getMessage("admin.corporateReport.col.accessEnd"),
                messages.getMessage("admin.corporateReport.col.status")
        ));
        for (CorporateEmployeeRow row : rows) {
            csv.append(line(
                    row.getStudentName(),
                    row.getEmail(),
                    row.getCourseTitle(),
                    row.getPercent() + "%",
                    row.getLastLessonTitle(),
                    row.getAccessEndDate().toLocalDate().toString(),
                    messages.getMessage("enum." + row.getStatus().name())
            ));
        }
        return csv.toString();
    }

    private int percentOf(Enrollment enrollment, Map<Long, CourseStructure> structures) {
        Long courseId = enrollment.getCourse().getId();
        if (!structures.containsKey(courseId)) {
            structures.put(courseId, courseService.getStructure(courseId));
        }
        return progressService.getProgressPercent(enrollment, structures.get(courseId));
    }

    private String line(String... values) {
        StringBuilder line = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                line.append(';');
            }
            String value = values[i] == null ? "" : values[i];
            line.append('"').append(neutralizeFormula(value).replace("\"", "\"\"")).append('"');
        }
        line.append("\r\n");
        return line.toString();
    }

    // Защита от CSV-инъекции (OWASP CSV Injection): Excel и LibreOffice выполняют ячейку как формулу,
    // если она начинается с = + - @, в том числе после пробелов, табуляции или переводов строки.
    // Апостроф в начале заставляет показать значение как обычный текст.
    private String neutralizeFormula(String value) {
        if (value.isEmpty()) {
            return value;
        }
        char first = value.charAt(0);
        if (first == '\t' || first == '\r') {
            return "'" + value;
        }
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (Character.isWhitespace(c) || Character.isISOControl(c)) {
                continue;
            }
            return FORMULA_PREFIXES.indexOf(c) >= 0 ? "'" + value : value;
        }
        return value;
    }
}
