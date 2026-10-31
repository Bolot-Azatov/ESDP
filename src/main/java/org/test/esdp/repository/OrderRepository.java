package org.test.esdp.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.test.esdp.model.Order;

import java.util.List;
import java.util.Optional;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<Order> findFirstByUserIdAndCourseIdAndStatus(Long userId,
                                                          Long courseId,
                                                          Order.OrderStatus status);

    List<Order> findAllByOrderByCreatedAtDesc();

    Page<Order> findByStatus(Order.OrderStatus status, Pageable pageable);

    Page<Order> findByUserId(Long userId, Pageable pageable);
}
