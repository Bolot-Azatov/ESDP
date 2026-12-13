package org.test.esdp.service;

import org.springframework.data.domain.Page;
import org.test.esdp.model.Order;
import org.test.esdp.model.Product;
import org.test.esdp.model.User;

import java.util.List;

public interface OrderService {

    Order create(User user, Long courseId);

    List<Order> getUserOrders(User user);

    Page<Order> getUserOrders(User user, int page, int size);

    List<Order> findAll();

    Page<Order> findPage(Order.OrderStatus status, int page, int size);

    Order getOrder(Long orderId);

    boolean markPaid(Long orderId);

    boolean markPaid(Long orderId, String paymentId);

    boolean cancel(Long orderId);

    Order createForProduct(User user, Long productId);

    boolean hasPaidProduct(User user, Long productId);

    List<Product> getPaidProducts(User user);

    void attachPaymentId(Long orderId, String paymentId);
}