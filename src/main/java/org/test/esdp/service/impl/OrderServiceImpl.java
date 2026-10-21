package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.OrderService;

import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CourseRepository courseRepository;

    @Override
    @Transactional
    public Order create(User user, Long courseId) {

        Course course = courseRepository.findByIdAndIsPublishedTrue(courseId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден или не опубликован")
        );

        Optional<Order> pendingOrder = orderRepository.findFirstByUserIdAndCourseIdAndStatus(
                user.getId(),
                courseId,
                Order.OrderStatus.PENDING
        );

        if (pendingOrder.isPresent()) {
            log.info("Возврат существующего заказа PENDING для пользователя {} и курса {}", user.getEmail(), courseId);
            return pendingOrder.get();
        }

        Order order = Order.builder()
                .user(user)
                .course(course)
                .amount(course.getPrice())
                .currency(course.getCurrency())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.save(order);
        log.info("Создан заказ {} (PENDING) для пользователя {}", savedOrder.getId(), user.getEmail());
        return savedOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> getUserOrders(User user) {
        if (user == null) {
            return List.of();
        }
        return orderRepository.findByUserIdOrderByCreatedAtDesc(user.getId());
    }
}