package org.test.esdp.service;

import org.test.esdp.model.Enrollment;
import org.test.esdp.model.User;

public interface SupportTransferService {

    int transferOpenThreads(Enrollment enrollment, User newCurator);
}
