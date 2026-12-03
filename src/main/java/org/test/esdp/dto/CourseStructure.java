package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Course;
import org.test.esdp.model.ModuleItem;

import java.util.List;
import java.util.Objects;

@Getter
@AllArgsConstructor
public class CourseStructure {

    private Course course;
    private List<ModuleView> modules;

    public List<ModuleItem> allItems() {
        return modules.stream()
                .flatMap(module -> module.getItems().stream())
                .toList();
    }

    public int mandatoryCount() {
        return (int) allItems().stream()
                .filter(item -> Boolean.TRUE.equals(item.getIsMandatory()))
                .count();
    }

    public int mandatoryModuleCount() {
        return (int) modules.stream()
                .filter(module -> module.getItems().stream()
                        .anyMatch(item -> Boolean.TRUE.equals(item.getIsMandatory())))
                .count();
    }

    public ModuleView moduleOf(ModuleItem item) {
        return modules.stream()
                .filter(module -> module.getItems().stream()
                        .anyMatch(i -> Objects.equals(i.getId(), item.getId())))
                .findFirst()
                .orElse(null);
    }
}
