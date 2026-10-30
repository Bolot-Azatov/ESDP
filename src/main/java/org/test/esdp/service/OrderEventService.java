package org.test.esdp.service;

import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;

public interface OrderEventService {
    void record(Order order, OrderEvent.Action action,
                Order.OrderStatus oldStatus, Order.OrderStatus newStatus, String comment);
    void recordFailure(Long orderId, String reason);
}
