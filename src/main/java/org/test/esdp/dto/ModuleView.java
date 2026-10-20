package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.test.esdp.model.Module;
import org.test.esdp.model.ModuleItem;

import java.util.List;

@Getter
@AllArgsConstructor
public class ModuleView {

    private Module module;
    private List<ModuleItem> items;
    private int number;
}
