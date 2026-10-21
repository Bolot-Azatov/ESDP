package org.test.esdp.service;

import org.test.esdp.model.Order;
import org.test.esdp.model.User;

public interface OrderService {

    public Order create(User user, Long courseId);
}
