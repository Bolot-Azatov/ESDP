package org.test.esdp.service;

import org.test.esdp.dto.TelegramUpdate;
import org.test.esdp.model.User;

import java.util.Optional;

public interface TelegramLinkService {

    Optional<String> createLink(User user);

    void handleUpdate(TelegramUpdate update);

    void unlink(User user);
}
