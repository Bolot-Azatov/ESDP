package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Course;
import org.test.esdp.model.ModuleItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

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

    public int moduleCount() {
        int count = 0;
        for (ModuleView module : modules) {
            if (!module.getItems().isEmpty()) {
                count++;
            }
        }
        return count;
    }

    public List<Integer> completedModuleNumbers(Set<Long> completedIds) {
        boolean courseDone = mandatoryCount() > 0 && allMandatoryCompleted(allItems(), completedIds);
        List<Integer> numbers = new ArrayList<>();

        for (ModuleView module : modules) {
            if (module.getItems().isEmpty()) {
                continue;
            }

            boolean hasMandatory = false;
            for (ModuleItem item : module.getItems()) {
                if (Boolean.TRUE.equals(item.getIsMandatory())) {
                    hasMandatory = true;
                    break;
                }
            }

            boolean done;
            if (hasMandatory) {
                done = allMandatoryCompleted(module.getItems(), completedIds);
            } else {
                done = courseDone || allCompleted(module.getItems(), completedIds);
            }

            if (done) {
                numbers.add(module.getNumber());
            }
        }

        return numbers;
    }

    private static boolean allMandatoryCompleted(List<ModuleItem> items, Set<Long> completedIds) {
        for (ModuleItem item : items) {
            if (Boolean.TRUE.equals(item.getIsMandatory()) && !completedIds.contains(item.getId())) {
                return false;
            }
        }
        return true;
    }

    private static boolean allCompleted(List<ModuleItem> items, Set<Long> completedIds) {
        for (ModuleItem item : items) {
            if (!completedIds.contains(item.getId())) {
                return false;
            }
        }
        return true;
    }

    public ModuleView moduleOf(ModuleItem item) {
        return modules.stream()
                .filter(module -> module.getItems().stream()
                        .anyMatch(i -> Objects.equals(i.getId(), item.getId())))
                .findFirst()
                .orElse(null);
    }
}
