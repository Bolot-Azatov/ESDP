package org.test.esdp.service;

import org.test.esdp.model.Enrollment;
import org.test.esdp.model.ModuleItem;

public interface ProgressService {

    void completeItem(Enrollment enrollment, ModuleItem item);
}
