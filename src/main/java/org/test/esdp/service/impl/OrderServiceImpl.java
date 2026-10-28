package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.service.OrderService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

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

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findByStatus(Order.OrderStatus status) {
        return orderRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Override
    @Transactional
    public boolean cancel(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден")
        );
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            log.info("Заказ {} не отменён: отменить можно только PENDING, а статус {}", orderId, order.getStatus());
            return false;
        }
        order.setStatus(Order.OrderStatus.CANCELLED);
        orderRepository.save(order);
        log.info("Заказ {} пользователя {} отменён", orderId, order.getUser().getEmail());
        return true;
    }

    @Override
    @Transactional
    public void markPaid(Long orderId) {
        Order order = orderRepository.findById(orderId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден")
        );

        if (order.getStatus() != Order.OrderStatus.PENDING) {
            log.info("Заказ {} уже обработан со статусом {}", orderId, order.getStatus());
            return;
        }

        order.setStatus(Order.OrderStatus.PAID);
        orderRepository.save(order);

        User user = order.getUser();
        Course course = order.getCourse();
        LocalDateTime now = LocalDateTime.now();
        int durationDays = course.getAccessDurationDays() != null ? course.getAccessDurationDays() : 90;

        Optional<Enrollment> enrollmentOpt = enrollmentRepository.findByUserIdAndCourseId(user.getId(), course.getId());
        if (enrollmentOpt.isEmpty()) {
            Enrollment enrollment = Enrollment.builder()
                    .user(user)
                    .course(course)
                    .sourceType(Enrollment.SourceType.PURCHASE)
                    .accessStartDate(now)
                    .accessEndDate(now.plusDays(durationDays))
                    .status(Enrollment.Status.ACTIVE)
                    .build();
            enrollmentRepository.save(enrollment);
            log.info("Выдан новый доступ к курсу {} для пользователя {}", course.getId(), user.getEmail());
        } else {
            Enrollment enrollment = enrollmentOpt.get();
            LocalDateTime baseDate = enrollment.getAccessEndDate() != null && enrollment.getAccessEndDate().isAfter(now)
                    ? enrollment.getAccessEndDate()
                    : now;
            enrollment.setAccessEndDate(baseDate.plusDays(durationDays));
            enrollment.setStatus(Enrollment.Status.ACTIVE);
            enrollmentRepository.save(enrollment);
            log.info("Продлён доступ к курсу {} для пользователя {} до {}", course.getId(), user.getEmail(), enrollment.getAccessEndDate());
        }
    }
}
