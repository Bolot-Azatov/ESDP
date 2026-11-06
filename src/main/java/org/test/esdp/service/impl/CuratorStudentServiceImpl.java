package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.DiagnosticSubmissionRowView;
import org.test.esdp.dto.StudentCardView;
import org.test.esdp.dto.StudentRow;
import org.test.esdp.dto.SubmissionRow;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.PracticeSubmission;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.repository.DiagnosticSubmissionRepository;
import org.test.esdp.repository.PracticeSubmissionRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.CuratorStudentService;
import org.test.esdp.service.ProgressService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Slf4j
public class CuratorStudentServiceImpl implements CuratorStudentService {

    private final CuratorEnrollmentRepository curatorEnrollmentRepository;
    private final CourseService courseService;
    private final ProgressService progressService;
    private final PracticeSubmissionRepository practiceSubmissionRepository;
    private final DiagnosticSubmissionRepository diagnosticSubmissionRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<StudentRow> getStudents(User user, int page, int size) {
        if (page < 0) {
            page = 0;
        }

        Page<Enrollment> enrollments = loadEnrollments(user, page, size);

        if (enrollments.getTotalPages() > 0 && page >= enrollments.getTotalPages()) {
            page = enrollments.getTotalPages() - 1;
            enrollments = loadEnrollments(user, page, size);
        }

        Map<Long, CourseStructure> structures = new HashMap<>();
        List<StudentRow> rows = new ArrayList<>();

        for (Enrollment enrollment : enrollments.getContent()) {
            Long courseId = enrollment.getCourse().getId();
            CourseStructure structure = structures.get(courseId);
            if (structure == null) {
                structure = courseService.getStructure(courseId);
                structures.put(courseId, structure);
            }

            int percent = progressService.getProgressPercent(enrollment, structure);

            String lastItemTitle = null;
            ModuleItem lastItem = enrollment.getLastOpenedItem();
            if (lastItem != null) {
                lastItemTitle = lastItem.getTitle();
            }

            User student = enrollment.getUser();
            String studentName = student.getFirstName() + " " + student.getLastName();

            rows.add(new StudentRow(
                    enrollment.getId(),
                    studentName,
                    student.getEmail(),
                    enrollment.getCourse().getTitle(),
                    percent,
                    lastItemTitle,
                    enrollment.getAccessEndDate(),
                    enrollment.getStatus()
            ));
        }

        return new PageImpl<>(rows, enrollments.getPageable(), enrollments.getTotalElements());
    }

    private Page<Enrollment> loadEnrollments(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("updatedAt").descending());

        if (user.getRole() == User.Role.ADMIN) {
            return curatorEnrollmentRepository.findAll(pageable);
        }

        return curatorEnrollmentRepository.findByAssignedCuratorId(user.getId(), pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public StudentCardView getStudentCard(User user, Long enrollmentId) {
        Optional<Enrollment> found = curatorEnrollmentRepository.findById(enrollmentId);
        if (found.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Ученик не найден");
        }
        Enrollment enrollment = found.get();

        if (user.getRole() != User.Role.ADMIN) {
            User curator = enrollment.getAssignedCurator();
            if (curator == null || !curator.getId().equals(user.getId())) {
                log.warn("Куратор {} попытался открыть чужого ученика, доступ id={}", user.getEmail(), enrollmentId);
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Это не ваш ученик");
            }
        }

        CourseStructure structure = courseService.getStructure(enrollment.getCourse().getId());
        int percent = progressService.getProgressPercent(enrollment, structure);

        Set<Long> completedSet = progressService.getCompletedItemIds(enrollment.getId());
        List<Long> completedItemIds = new ArrayList<>(completedSet);

        List<SubmissionRow> submissions = new ArrayList<>();
        List<PracticeSubmission> practiceSubmissions = practiceSubmissionRepository.findByEnrollmentIdOrderByCreatedAtDesc(enrollment.getId());
        for (PracticeSubmission submission : practiceSubmissions) {
            submissions.add(new SubmissionRow(
                    submission.getId(),
                    submission.getModuleItem().getTitle(),
                    submission.getCreatedAt(),
                    submission.getStatus()
            ));
        }

        User student = enrollment.getUser();

        List<DiagnosticSubmissionRowView> diagnosticSubmissions = diagnosticSubmissionRepository
                .findHistory(student.getId(), enrollment.getCourse().getId())
                .stream()
                .map(DiagnosticSubmissionRowView::from)
                .toList();

        return new StudentCardView(
                student.getFirstName() + " " + student.getLastName(),
                student.getEmail(),
                student.getPhone(),
                enrollment.getCourse().getTitle(),
                percent,
                enrollment.getAccessEndDate(),
                enrollment.getStatus(),
                structure.getModules(),
                completedItemIds,
                submissions,
                diagnosticSubmissions
        );
    }
}