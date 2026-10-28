package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.dto.CourseStructure;
import org.test.esdp.dto.StudentRow;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;
import org.test.esdp.model.User;
import org.test.esdp.repository.CuratorEnrollmentRepository;
import org.test.esdp.service.CourseService;
import org.test.esdp.service.CuratorStudentService;
import org.test.esdp.service.ProgressService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CuratorStudentServiceImpl implements CuratorStudentService {

    private final CuratorEnrollmentRepository curatorEnrollmentRepository;
    private final CourseService courseService;
    private final ProgressService progressService;

    @Override
    @Transactional(readOnly = true)
    public List<StudentRow> getStudents(User user) {
        List<Enrollment> enrollments;
        if (user.getRole() == User.Role.ADMIN) {
            enrollments = curatorEnrollmentRepository.findAllByOrderByUpdatedAtDesc();
        } else {
            enrollments = curatorEnrollmentRepository.findByAssignedCuratorIdOrderByUpdatedAtDesc(user.getId());
        }

        Map<Long, CourseStructure> structures = new HashMap<>();
        List<StudentRow> rows = new ArrayList<>();

        for (Enrollment enrollment : enrollments) {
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

        return rows;
    }
}