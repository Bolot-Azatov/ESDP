package org.test.esdp.service;

import org.test.esdp.dto.ModuleForm;
import org.test.esdp.dto.ModuleItemForm;
import org.test.esdp.model.Course;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;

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
    List<ModuleItem> getItems(Long moduleId);
    ModuleItem getItem(Long itemId);
    ModuleItem toggleItem(Long itemId);
    int nextItemNumber(Long moduleId);
    ModuleItem createItem(Long moduleId, ModuleItemForm form);
    ModuleItemForm toItemForm(Long itemId);
    ModuleItem updateItem(Long itemId, ModuleItemForm form);
    Module moveModule(Long moduleId, boolean up);
    ModuleItem moveItem(Long itemId, boolean up);
}
