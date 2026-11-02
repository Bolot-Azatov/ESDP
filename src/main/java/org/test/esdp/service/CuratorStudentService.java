package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.dto.StudentCardView;
import org.test.esdp.dto.StudentRow;
import org.test.esdp.model.User;

public interface CuratorStudentService {

    Page<StudentRow> getStudents(User user, int page, int size);

    StudentCardView getStudentCard(User user, Long enrollmentId);
}