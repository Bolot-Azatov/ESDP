package org.test.esdp.service;

import org.test.esdp.model.User;

public interface NotificationService {

    void notifyUser(User recipient, String messageKey, String path);

    void notifyAdmins(String messageKey, String path);
}
