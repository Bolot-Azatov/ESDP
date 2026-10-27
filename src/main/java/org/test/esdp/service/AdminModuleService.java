package org.test.esdp.service;

import org.test.esdp.dto.ModuleForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;

import java.util.List;

public interface AdminModuleService {
    Course getCourse(Long courseId);
    List<Module> getModules(Long courseId);
    Module getModule(Long moduleId);
    int nextModuleNumber(Long courseId);
    Module createModule(Long courseId, ModuleForm form);
    ModuleForm toModuleForm(Long moduleId);
    Module updateModule(Long moduleId, ModuleForm form);
    Module toggleModule(Long moduleId);
}
