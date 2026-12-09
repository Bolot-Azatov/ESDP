package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.support.MessageSourceAccessor;
import org.test.esdp.dto.CorporateCompanyView;
import org.test.esdp.dto.CorporateEmployeeRow;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.model.Company;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.ProgressService;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CorporateReportServiceImplTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;
    @Mock
    private CourseService courseService;
    @Mock
    private ProgressService progressService;
    @Mock
    private MessageSourceAccessor messages;

    @InjectMocks
    private CorporateReportServiceImpl reportService;

    @Test
    void companiesAreGroupedWithAverageProgress() {
        Course course = course(5L);
        User anna = user(1L, "Анна", "Иванова");
        User boris = user(2L, "Борис", "Петров");
        Enrollment alpha1 = enrollment(anna, course, "Альфа");
        Enrollment alpha2 = enrollment(boris, course, "Альфа");
        Enrollment beta = enrollment(user(3L, "Вера", "Сидорова"), course, "Бета");
        CourseStructure structure = new CourseStructure(course, List.of());
        when(enrollmentRepository.findCorporateWithDetails()).thenReturn(List.of(alpha1, alpha2, beta));
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(progressService.getProgressPercent(alpha1, structure)).thenReturn(40);
        when(progressService.getProgressPercent(alpha2, structure)).thenReturn(80);
        when(progressService.getProgressPercent(beta, structure)).thenReturn(10);

        List<CorporateCompanyView> companies = reportService.getCompanies();

        assertEquals(2, companies.size());
        assertEquals("Альфа", companies.get(0).getCompanyName());
        assertEquals(2, companies.get(0).getEmployees());
        assertEquals(60, companies.get(0).getAveragePercent());
        assertEquals("Бета", companies.get(1).getCompanyName());
        assertEquals(10, companies.get(1).getAveragePercent());
        verify(courseService, times(1)).getStructure(5L);
    }

    @Test
    void employeeOnTwoCoursesIsCountedOnce() {
        User anna = user(1L, "Анна", "Иванова");
        Enrollment first = enrollment(anna, course(5L), "Альфа");
        Enrollment second = enrollment(anna, course(6L), "Альфа");
        when(enrollmentRepository.findCorporateWithDetails()).thenReturn(List.of(first, second));

        List<CorporateCompanyView> companies = reportService.getCompanies();

        assertEquals(1, companies.get(0).getEmployees());
    }

    @Test
    void employeeRowsContainProgressAndLastLesson() {
        Course course = course(5L);
        Enrollment enrollment = enrollment(user(1L, "Анна", "Иванова"), course, "Альфа");
        ModuleItem lesson = new ModuleItem();
        lesson.setTitle("Сон и мозг");
        enrollment.setLastOpenedItem(lesson);
        CourseStructure structure = new CourseStructure(course, List.of());
        when(enrollmentRepository.findCorporateByCompany("Альфа")).thenReturn(List.of(enrollment));
        when(courseService.getStructure(5L)).thenReturn(structure);
        when(progressService.getProgressPercent(enrollment, structure)).thenReturn(25);

        List<CorporateEmployeeRow> rows = reportService.getEmployees("Альфа");

        assertEquals(1, rows.size());
        assertEquals("Анна Иванова", rows.get(0).getStudentName());
        assertEquals("Курс 5", rows.get(0).getCourseTitle());
        assertEquals(25, rows.get(0).getPercent());
        assertEquals("Сон и мозг", rows.get(0).getLastLessonTitle());
    }

    @Test
    void employeeWithoutOpenedLessonHasNoLastLesson() {
        Course course = course(5L);
        Enrollment enrollment = enrollment(user(1L, "Анна", "Иванова"), course, "Альфа");
        when(enrollmentRepository.findCorporateByCompany("Альфа")).thenReturn(List.of(enrollment));

        List<CorporateEmployeeRow> rows = reportService.getEmployees("Альфа");

        assertNull(rows.get(0).getLastLessonTitle());
    }

    @Test
    void csvHasHeaderAndEscapesQuotesAndSemicolons() {
        when(messages.getMessage(anyString())).thenReturn("H");
        CorporateEmployeeRow row = new CorporateEmployeeRow(
                "Анна \"Аня\" Иванова", "anna@test.kg", "Курс; первый", 50, null,
                LocalDateTime.of(2027, 1, 15, 10, 0), Enrollment.Status.ACTIVE);

        String csv = reportService.toCsv(List.of(row));
        String[] lines = csv.split("\r\n");

        assertEquals(2, lines.length);
        assertEquals("\"H\";\"H\";\"H\";\"H\";\"H\";\"H\";\"H\"", lines[0]);
        assertTrue(lines[1].startsWith("\"Анна \"\"Аня\"\" Иванова\";\"anna@test.kg\";\"Курс; первый\";\"50%\";\"\";\"2027-01-15\""));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "=1+1", "+1+1", "-1+1", "@SUM(A1:A2)",
            "=HYPERLINK(\"http://evil.example\",\"x\")",
            " =1+1", "   +1", "\t=1+1", "\n=1+1", "\r=1+1", "\r\n@cmd"
    })
    void csvNeutralizesFormulaAtTheStartOfCell(String name) {
        when(messages.getMessage(anyString())).thenReturn("H");

        String csv = reportService.toCsv(List.of(row(name, "Курс", null)));

        assertTrue(csv.contains("\"'" + name.replace("\"", "\"\"") + "\""),
                "ячейка должна начинаться с апострофа: " + csv);
    }

    @Test
    void csvNeutralizesFormulaInAnyColumn() {
        when(messages.getMessage(anyString())).thenReturn("H");

        String csv = reportService.toCsv(List.of(row("Анна Иванова", "=cmd|' /C calc'!A0", "@lesson")));

        assertTrue(csv.contains("\"'=cmd|' /C calc'!A0\""));
        assertTrue(csv.contains("\"'@lesson\""));
    }

    @Test
    void csvKeepsOrdinaryValuesAsIs() {
        when(messages.getMessage(anyString())).thenReturn("H");

        String csv = reportService.toCsv(List.of(row("Анна-Мария 1+1", "Курс - первый", "Урок @home")));
        String data = csv.split("\r\n")[1];

        assertTrue(data.startsWith("\"Анна-Мария 1+1\";\"user@test.kg\";\"Курс - первый\";\"50%\";\"Урок @home\";\"2027-01-15\""), data);
        assertFalse(data.contains("'"));
    }

    private CorporateEmployeeRow row(String name, String course, String lastLesson) {
        return new CorporateEmployeeRow(name, "user@test.kg", course, 50, lastLesson,
                LocalDateTime.of(2027, 1, 15, 10, 0), Enrollment.Status.ACTIVE);
    }

    private Course course(Long id) {
        Course course = Course.builder().title("Курс " + id).build();
        course.setId(id);
        return course;
    }

    private User user(Long id, String firstName, String lastName) {
        User user = new User();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setEmail("user" + id + "@test.kg");
        return user;
    }

    private Enrollment enrollment(User user, Course course, String company) {
        Enrollment enrollment = Enrollment.builder()
                .user(user)
                .course(course)
                .sourceType(Enrollment.SourceType.CORPORATE)
                .company(Company.builder().name(company).build())
                .accessEndDate(LocalDateTime.of(2027, 1, 1, 0, 0))
                .build();
        return enrollment;
    }
}
