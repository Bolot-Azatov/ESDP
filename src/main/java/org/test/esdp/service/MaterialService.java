package org.test.esdp.service;

import org.test.esdp.dto.StudentMaterialView;
import org.test.esdp.model.User;

import java.util.List;

public interface MaterialService {

    List<StudentMaterialView> getMaterialsForUser(User user);
}