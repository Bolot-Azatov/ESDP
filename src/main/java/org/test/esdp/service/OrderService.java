package org.test.esdp.service;

import org.test.esdp.model.Order;
import org.test.esdp.model.User;

import java.util.List;

public interface OrderService {

    Order create(User user, Long courseId);

    List<Order> getUserOrders(User user);

    List<Order> findAll();

    List<Order> findByStatus(Order.OrderStatus status);

    Order getOrder(Long orderId);

    void markPaid(Long orderId);

    boolean cancel(Long orderId);
}