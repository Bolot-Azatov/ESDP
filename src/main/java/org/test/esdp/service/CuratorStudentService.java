package org.test.esdp.service;

import org.test.esdp.dto.StudentCardView;
import org.test.esdp.dto.StudentRow;
import org.test.esdp.model.User;

import java.util.List;

public interface CuratorStudentService {

    List<StudentRow> getStudents(User user);

    StudentCardView getStudentCard(User user, Long enrollmentId);
}