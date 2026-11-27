package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Module;

@Getter
@AllArgsConstructor
public class ModuleProgressView {

    private Module module;
    private int number;
    private int completedItems;
    private int totalItems;

    public boolean isCompleted() {
        return totalItems > 0 && completedItems == totalItems;
    }

    public int getPercent() {
        if (totalItems == 0) {
            return 0;
        }
        return completedItems * 100 / totalItems;
    }
}
