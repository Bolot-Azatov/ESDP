package org.test.esdp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.*;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.ProductRepository;
import org.test.esdp.repository.UserRepository;
import org.test.esdp.service.OrderEventService;
import org.test.esdp.service.OrderService;
import org.test.esdp.util.LogMasks;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    private final OrderRepository orderRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final OrderEventService orderEventService;
    private final Clock clock;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public Order create(User user, Long courseId) {

        Course course = courseRepository.findByIdAndIsPublishedTrue(courseId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Курс не найден или не опубликован")
        );

        lockUser(user);

        Optional<Order> pendingOrder = orderRepository.findFirstByUserIdAndCourseIdAndStatus(
                user.getId(),
                courseId,
                Order.OrderStatus.PENDING
        );

        if (pendingOrder.isPresent()) {
            log.info("Возврат существующего заказа PENDING для пользователя id={} и курса {}", user.getId(), courseId);
            return pendingOrder.get();
        }

        Order order = Order.builder()
                .user(user)
                .course(course)
                .amount(course.getPrice())
                .currency(course.getCurrency())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder = orderRepository.saveAndFlush(order);
        log.info("Создан заказ {} (PENDING) для пользователя id={}", savedOrder.getId(), user.getId());
        orderEventService.record(savedOrder, OrderEvent.Action.CREATED, null, Order.OrderStatus.PENDING,
                "Курс «" + course.getTitle() + "», сумма " + savedOrder.getAmount() + " " + savedOrder.getCurrency());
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
    public Page<Order> getUserOrders(User user, int page, int size) {
        if (user == null) {
            return Page.empty();
        }
        Page<Order> orders = loadUserPage(user.getId(), Math.max(page, 0), size);
        if (orders.getTotalPages() > 0 && orders.getNumber() >= orders.getTotalPages()) {
            orders = loadUserPage(user.getId(), orders.getTotalPages() - 1, size);
        }
        return orders;
    }

    private Page<Order> loadUserPage(Long userId, int page, int size) {
        return orderRepository.findByUserId(userId,
                PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending())));
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> findAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Order> findPage(Order.OrderStatus status, int page, int size) {
        Page<Order> orders = loadPage(status, Math.max(page, 0), size);
        if (orders.getTotalPages() > 0 && orders.getNumber() >= orders.getTotalPages()) {
            orders = loadPage(status, orders.getTotalPages() - 1, size);
        }
        return orders;
    }

    private Page<Order> loadPage(Order.OrderStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending().and(Sort.by("id").descending()));
        if (status == null) {
            return orderRepository.findAll(pageable);
        }
        return orderRepository.findByStatus(status, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getOrder(Long orderId) {
        return orderRepository.findById(orderId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден")
        );
    }

    @Override
    @Transactional
    public boolean cancel(Long orderId) {
        LocalDateTime now = LocalDateTime.now(clock);
        int updated = orderRepository.changeStatus(orderId, Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED, now);
        Order order = findOrder(orderId, "отмена");

        if (updated == 0) {
            log.warn("Заказ {} не отменён: отменить можно только PENDING, а статус {}", orderId, order.getStatus());
            orderEventService.recordFailure(orderId, "отмена отклонена, статус " + order.getStatus());
            return false;
        }

        log.info("Заказ {} пользователя id={} отменён", orderId, order.getUser().getId());
        orderEventService.record(order, OrderEvent.Action.CANCELLED,
                Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED, null);
        return true;
    }

    @Override
    @Transactional
    public boolean markPaid(Long orderId) {
        return markPaid(orderId, null);
    }

    @Override
    @Transactional
    public boolean markPaid(Long orderId, String paymentId) {
        LocalDateTime now = LocalDateTime.now(clock);
        String payment = paymentId == null || paymentId.isBlank() ? null : paymentId.trim();
        int updated = payment == null
                ? orderRepository.markPaid(orderId, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)
                : orderRepository.markPaidWithPayment(orderId, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now, payment);
        Order order = findOrder(orderId, "оплата");

        if (updated == 0) {
            log.warn("Заказ {} уже обработан со статусом {}", orderId, order.getStatus());
            orderEventService.recordFailure(orderId, "оплата отклонена, статус " + order.getStatus());
            return false;
        }

        orderEventService.record(order, OrderEvent.Action.PAID, Order.OrderStatus.PENDING, Order.OrderStatus.PAID,
                "Сумма " + order.getAmount() + " " + order.getCurrency());
        if (order.getCourse() != null) {
            grantAccess(order);
        }
        return true;
    }

    @Override
    @Transactional
    public Order createForProduct(User user, Long productId) {
        Product product = productRepository.findByIdAndIsPublishedTrue(productId).orElseThrow(
                () -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Продукт не найден или не опубликован")
        );

        lockUser(user);

        Optional<Order> pendingOrder = orderRepository.findFirstByUserIdAndProductIdAndStatus(
                user.getId(),
                productId,
                Order.OrderStatus.PENDING
        );

        if (pendingOrder.isPresent()) {
            log.info("Возврат существующего заказа PENDING для пользователя id={} и продукта {}", user.getId(), productId);
            return pendingOrder.get();
        }

        Order order = Order.builder()
                .user(user)
                .product(product)
                .amount(product.getPrice())
                .currency(product.getCurrency())
                .status(Order.OrderStatus.PENDING)
                .build();

        Order savedOrder;
        try {
            savedOrder = orderRepository.saveAndFlush(order);
        } catch (DataIntegrityViolationException e) {
            Optional<Order> existing = orderRepository.findFirstByUserIdAndProductIdAndStatus(
                    user.getId(),
                    productId,
                    Order.OrderStatus.PENDING
            );
            if (existing.isEmpty()) {
                throw e;
            }
            log.info("Повторный заказ PENDING для пользователя id={} и продукта {} не создан", user.getId(), productId);
            return existing.get();
        }
        log.info("Создан заказ {} (PENDING) на продукт {} для пользователя {}",
                savedOrder.getId(), productId, LogMasks.maskEmail(user.getEmail()));
        orderEventService.record(savedOrder, OrderEvent.Action.CREATED, null, Order.OrderStatus.PENDING,
                "Продукт «" + product.getTitle() + "», сумма " + savedOrder.getAmount() + " " + savedOrder.getCurrency());
        return savedOrder;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean hasPaidProduct(User user, Long productId) {
        if (user == null || user.getId() == null || productId == null) {
            return false;
        }
        return orderRepository.existsByUserIdAndProductIdAndStatus(
                user.getId(),
                productId,
                Order.OrderStatus.PAID
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<Product> getPaidProducts(User user) {
        List<Product> products = new ArrayList<>();
        if (user == null || user.getId() == null) {
            return products;
        }
        Set<Long> seen = new HashSet<>();
        for (Order order : orderRepository.findPaidProductOrders(user.getId(), Order.OrderStatus.PAID)) {
            Product product = order.getProduct();
            if (seen.add(product.getId())) {
                products.add(product);
            }
        }
        return products;
    }

    private void lockUser(User user) {
        userRepository.findByIdForUpdate(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Пользователь не найден"));
    }

    @Override
    @Transactional
    public void attachPaymentId(Long orderId, String paymentId) {
        if (paymentId == null || paymentId.isBlank()) {
            return;
        }
        Order order = findOrder(orderId, "привязка paymentId");
        if (order.getStatus() != Order.OrderStatus.PENDING) {
            log.warn("paymentId {} не привязан к заказу {}: статус {}, сохранённый paymentId {}",
                    paymentId, orderId, order.getStatus(), order.getPaymentId());
            return;
        }
        order.setPaymentId(paymentId.trim());
        orderRepository.save(order);
    }

    private void grantAccess(Order order) {
        User user = order.getUser();
        Course course = order.getCourse();
        LocalDateTime now = LocalDateTime.now(clock);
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
            log.info("Выдан новый доступ к курсу {} для пользователя id={}", course.getId(), user.getId());
            orderEventService.record(order, OrderEvent.Action.ACCESS_GRANTED, null, null,
                    "Новый доступ до " + enrollment.getAccessEndDate().format(DATE));
        } else {
            Enrollment enrollment = enrollmentOpt.get();
            LocalDateTime baseDate = now;
            if (enrollment.getAccessEndDate() != null && enrollment.getAccessEndDate().isAfter(now)) {
                baseDate = enrollment.getAccessEndDate();
            }
            enrollment.setAccessEndDate(baseDate.plusDays(durationDays));
            enrollment.setStatus(Enrollment.Status.ACTIVE);
            enrollment.setSourceType(Enrollment.SourceType.PURCHASE);
            enrollment.setCompany(null);
            enrollmentRepository.save(enrollment);
            log.info("Продлён доступ к курсу {} для пользователя id={} до {}", course.getId(), user.getId(), enrollment.getAccessEndDate());
            orderEventService.record(order, OrderEvent.Action.ACCESS_GRANTED, null, null,
                    "Доступ продлён до " + enrollment.getAccessEndDate().format(DATE));
        }
    }

    private Order findOrder(Long orderId, String action) {
        Optional<Order> order = orderRepository.findById(orderId);
        if (order.isEmpty()) {
            log.warn("Заказ {} не найден ({})", orderId, action);
            orderEventService.recordFailure(orderId, action + ": заказ не найден");
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Заказ не найден");
        }
        return order.get();
    }
}
