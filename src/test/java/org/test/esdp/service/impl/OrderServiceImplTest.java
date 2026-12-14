package org.test.esdp.service.impl;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.InOrder;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.repository.UserRepository;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.model.*;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.ProductRepository;
import org.test.esdp.service.OrderEventService;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith({MockitoExtension.class, OutputCaptureExtension.class})
class OrderServiceImplTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private OrderEventService orderEventService;

    @Spy
    private Clock clock = Clock.fixed(Instant.parse("2026-12-01T10:00:00Z"), ZoneId.of("Asia/Bishkek"));

    @InjectMocks
    private OrderServiceImpl orderService;

    @Mock
    private ProductRepository productRepository;

    @Mock
    private UserRepository userRepository;

    @BeforeEach
    void lockUserStub() {
        lenient().when(userRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(user()));
    }

    @Test
    void secondMarkPaidDoesNotExtendAccessAgain() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PAID);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now))
                .thenReturn(1)
                .thenReturn(0);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        boolean first = orderService.markPaid(10L);
        boolean second = orderService.markPaid(10L);

        assertTrue(first);
        assertFalse(second);
        verify(orderRepository, times(2))
                .markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
        verify(orderEventService, times(1)).recordFailure(eq(10L), anyString());
    }

    @Test
    void alreadyProcessedOrderIsNotPaid() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.CANCELLED);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(0);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        boolean result = orderService.markPaid(10L);

        assertFalse(result);
        verify(enrollmentRepository, never()).save(any(Enrollment.class));
    }

    @Test
    void secondCancelIsRejected() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.CANCELLED);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED, now))
                .thenReturn(1)
                .thenReturn(0);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        assertTrue(orderService.cancel(10L));
        assertFalse(orderService.cancel(10L));
    }

    @Test
    void createWithUnpublishedCourseIsNotFound() {
        User user = user();
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.create(user, 5L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(orderRepository, never()).saveAndFlush(any(Order.class));
    }

    @Test
    void createReturnsExistingPendingOrder() {
        User user = user();
        Course course = course(30);
        Order pending = order(Order.OrderStatus.PENDING);
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.of(course));
        when(orderRepository.findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.of(pending));

        Order result = orderService.create(user, 5L);

        assertEquals(pending, result);
        verify(orderRepository, never()).saveAndFlush(any(Order.class));
        verifyNoInteractions(orderEventService);
    }

    @Test
    void createLocksUserBeforeLookingForPendingOrder() {
        User user = user();
        Order pending = order(Order.OrderStatus.PENDING);
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.of(course(30)));
        when(orderRepository.findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.of(pending));

        Order result = orderService.create(user, 5L);

        assertEquals(pending, result);
        InOrder inOrder = inOrder(userRepository, orderRepository);
        inOrder.verify(userRepository).findByIdForUpdate(1L);
        inOrder.verify(orderRepository).findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING);
    }

    @Test
    void createFailsWholeWhenEventIsNotSaved() {
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.of(course(30)));
        when(orderRepository.findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.empty());
        when(orderRepository.saveAndFlush(any(Order.class))).thenReturn(order(Order.OrderStatus.PENDING));
        doThrow(new IllegalStateException("db")).when(orderEventService)
                .record(any(), any(), any(), any(), any());

        assertThrows(IllegalStateException.class, () -> orderService.create(user(), 5L));
    }

    @Test
    void orderCreationMethodsAreTransactional() throws Exception {
        assertNotNull(OrderServiceImpl.class.getMethod("create", User.class, Long.class)
                .getAnnotation(Transactional.class));
        assertNotNull(OrderServiceImpl.class.getMethod("createForProduct", User.class, Long.class)
                .getAnnotation(Transactional.class));
    }

    @Test
    void createSavesNewPendingOrderWithCoursePrice() {
        User user = user();
        Course course = course(30);
        course.setPrice(new BigDecimal("1500.00"));
        course.setCurrency("KGS");
        Order saved = order(Order.OrderStatus.PENDING);
        saved.setAmount(new BigDecimal("1500.00"));
        saved.setCurrency("KGS");
        when(courseRepository.findByIdAndIsPublishedTrue(5L)).thenReturn(Optional.of(course));
        when(orderRepository.findFirstByUserIdAndCourseIdAndStatus(1L, 5L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.empty());
        when(orderRepository.saveAndFlush(any(Order.class))).thenReturn(saved);

        Order result = orderService.create(user, 5L);

        assertEquals(saved, result);
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).saveAndFlush(captor.capture());
        Order created = captor.getValue();
        assertEquals(user, created.getUser());
        assertEquals(course, created.getCourse());
        assertEquals(new BigDecimal("1500.00"), created.getAmount());
        assertEquals("KGS", created.getCurrency());
        assertEquals(Order.OrderStatus.PENDING, created.getStatus());
        verify(orderEventService).record(saved, OrderEvent.Action.CREATED, null, Order.OrderStatus.PENDING,
                "Курс «Курс», сумма 1500.00 KGS");
    }

    @Test
    void firstPurchaseCreatesEnrollmentForCourseDurationAndSetsPaidAt() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PENDING);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        boolean result = orderService.markPaid(10L);

        assertTrue(result);
        verify(orderRepository).markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now);
        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        Enrollment saved = captor.getValue();
        assertEquals(Enrollment.Status.ACTIVE, saved.getStatus());
        assertEquals(Enrollment.SourceType.PURCHASE, saved.getSourceType());
        assertEquals(now, saved.getAccessStartDate());
        assertEquals(now.plusDays(30), saved.getAccessEndDate());
    }

    @Test
    void firstPurchaseWithoutDurationGivesNinetyDays() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PENDING);
        order.getCourse().setAccessDurationDays(null);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        orderService.markPaid(10L);

        ArgumentCaptor<Enrollment> captor = ArgumentCaptor.forClass(Enrollment.class);
        verify(enrollmentRepository).save(captor.capture());
        assertEquals(now.plusDays(90), captor.getValue().getAccessEndDate());
    }

    @Test
    void repeatPurchaseExtendsActiveAccessFromEndDate() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PENDING);
        LocalDateTime oldEnd = now.plusDays(10);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, oldEnd, now);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        orderService.markPaid(10L);

        assertEquals(oldEnd.plusDays(30), existing.getAccessEndDate());
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
        verify(enrollmentRepository).save(existing);
    }

    @Test
    void purchaseOnCorporateEnrollmentDetachesCompany() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PENDING);
        Enrollment existing = enrollment(Enrollment.Status.ACTIVE, now.plusDays(10), now);
        existing.setSourceType(Enrollment.SourceType.CORPORATE);
        existing.setCompany(Company.builder().name("ООО Альфа").build());
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        orderService.markPaid(10L);

        assertEquals(Enrollment.SourceType.PURCHASE, existing.getSourceType());
        assertNull(existing.getCompany());
    }

    @Test
    void repeatPurchaseExtendsExpiredAccessFromToday() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PENDING);
        Enrollment existing = enrollment(Enrollment.Status.EXPIRED, now.minusDays(5), now);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        orderService.markPaid(10L);

        assertEquals(now.plusDays(30), existing.getAccessEndDate());
        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
    }

    @Test
    void paymentUnblocksBlockedEnrollment() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.PENDING);
        Enrollment existing = enrollment(Enrollment.Status.BLOCKED, now.plusDays(10), now);
        when(orderRepository.markPaid(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.of(existing));

        orderService.markPaid(10L);

        assertEquals(Enrollment.Status.ACTIVE, existing.getStatus());
    }

    @Test
    void cancelPendingOrderDoesNotGrantAccess() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = order(Order.OrderStatus.CANCELLED);
        when(orderRepository.changeStatus(10L, Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED, now)).thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        boolean result = orderService.cancel(10L);

        assertTrue(result);
        verifyNoInteractions(enrollmentRepository);
        verify(orderEventService).record(order, OrderEvent.Action.CANCELLED,
                Order.OrderStatus.PENDING, Order.OrderStatus.CANCELLED, null);
    }

    @Test
    void createForProductWithUnpublishedProductIsNotFound() {
        User user = user();
        when(productRepository.findByIdAndIsPublishedTrue(7L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> orderService.createForProduct(user, 7L));

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(orderRepository, never()).saveAndFlush(any(Order.class));
    }

    @Test
    void createForProductReturnsExistingPendingOrder() {
        User user = user();
        Product product = product();
        Order pending = productOrder(Order.OrderStatus.PENDING);
        when(productRepository.findByIdAndIsPublishedTrue(7L)).thenReturn(Optional.of(product));
        when(orderRepository.findFirstByUserIdAndProductIdAndStatus(1L, 7L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.of(pending));

        Order result = orderService.createForProduct(user, 7L);

        assertEquals(pending, result);
        verify(orderRepository, never()).saveAndFlush(any(Order.class));
        verifyNoInteractions(orderEventService);
    }

    @Test
    void createForProductLocksUserBeforeLookingForPendingOrder() {
        Order pending = productOrder(Order.OrderStatus.PENDING);
        when(productRepository.findByIdAndIsPublishedTrue(7L)).thenReturn(Optional.of(product()));
        when(orderRepository.findFirstByUserIdAndProductIdAndStatus(1L, 7L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.of(pending));

        Order result = orderService.createForProduct(user(), 7L);

        assertEquals(pending, result);
        InOrder inOrder = inOrder(userRepository, orderRepository);
        inOrder.verify(userRepository).findByIdForUpdate(1L);
        inOrder.verify(orderRepository).findFirstByUserIdAndProductIdAndStatus(1L, 7L, Order.OrderStatus.PENDING);
    }

    @Test
    void createForProductSavesNewPendingOrder() {
        User user = user();
        Product product = product();
        Order saved = productOrder(Order.OrderStatus.PENDING);
        saved.setAmount(new BigDecimal("990.00"));
        saved.setCurrency("KGS");
        when(productRepository.findByIdAndIsPublishedTrue(7L)).thenReturn(Optional.of(product));
        when(orderRepository.findFirstByUserIdAndProductIdAndStatus(1L, 7L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.empty());
        when(orderRepository.saveAndFlush(any(Order.class))).thenReturn(saved);

        Order result = orderService.createForProduct(user, 7L);

        assertEquals(saved, result);
        ArgumentCaptor<Order> captor = ArgumentCaptor.forClass(Order.class);
        verify(orderRepository).saveAndFlush(captor.capture());
        Order created = captor.getValue();
        assertEquals(product, created.getProduct());
        assertEquals(new BigDecimal("990.00"), created.getAmount());
        assertEquals("KGS", created.getCurrency());
        assertEquals(Order.OrderStatus.PENDING, created.getStatus());
        verify(orderEventService).record(saved, OrderEvent.Action.CREATED, null, Order.OrderStatus.PENDING,
                "Продукт «Гайд по сну», сумма 990.00 KGS");
    }

    @Test
    void markPaidForProductDoesNotCreateEnrollment() {
        LocalDateTime now = LocalDateTime.now(clock);
        Order order = productOrder(Order.OrderStatus.PENDING);
        order.setAmount(new BigDecimal("990.00"));
        order.setCurrency("KGS");
        when(orderRepository.markPaid(20L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now)).thenReturn(1);
        when(orderRepository.findById(20L)).thenReturn(Optional.of(order));

        boolean result = orderService.markPaid(20L);

        assertTrue(result);
        verifyNoInteractions(enrollmentRepository);
        verify(orderEventService).record(order, OrderEvent.Action.PAID,
                Order.OrderStatus.PENDING, Order.OrderStatus.PAID, "Сумма 990.00 KGS");
    }

    @Test
    void hasPaidProductChecksRepositoryAndHandlesNulls() {
        User user = user();
        when(orderRepository.existsByUserIdAndProductIdAndStatus(1L, 7L, Order.OrderStatus.PAID))
                .thenReturn(true);

        assertTrue(orderService.hasPaidProduct(user, 7L));
        assertFalse(orderService.hasPaidProduct(null, 7L));
        assertFalse(orderService.hasPaidProduct(user, null));
    }

    @Test
    void paymentIdIsSavedInTheSameUpdateAsPaidStatus() {
        LocalDateTime now = LocalDateTime.now(clock);
        when(orderRepository.markPaidWithPayment(10L, Order.OrderStatus.PENDING, Order.OrderStatus.PAID, now, "555"))
                .thenReturn(1);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order(Order.OrderStatus.PAID)));
        when(enrollmentRepository.findByUserIdAndCourseId(1L, 5L)).thenReturn(Optional.empty());

        assertTrue(orderService.markPaid(10L, " 555 "));

        verify(orderRepository, never()).markPaid(any(), any(), any(), any());
        verify(enrollmentRepository).save(any(Enrollment.class));
    }

    @Test
    void paymentIdIsNotOverwrittenOnPaidOrder() {
        Order order = order(Order.OrderStatus.PAID);
        order.setPaymentId("555");
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        orderService.attachPaymentId(10L, "777");

        assertEquals("555", order.getPaymentId());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void paymentIdIsAttachedToPendingOrder() {
        Order order = order(Order.OrderStatus.PENDING);
        when(orderRepository.findById(10L)).thenReturn(Optional.of(order));

        orderService.attachPaymentId(10L, " 777 ");

        assertEquals("777", order.getPaymentId());
        verify(orderRepository).save(order);
    }

    private static User user() {
        User user = new User();
        user.setId(1L);
        user.setEmail("student@test.local");
        return user;
    }

    private static Course course(Integer days) {
        Course course = new Course();
        course.setId(5L);
        course.setTitle("Курс");
        course.setAccessDurationDays(days);
        return course;
    }

    private static Order order(Order.OrderStatus status) {
        Order order = new Order();
        order.setId(10L);
        order.setUser(user());
        order.setCourse(course(30));
        order.setStatus(status);
        return order;
    }

    private static Enrollment enrollment(Enrollment.Status status, LocalDateTime endDate, LocalDateTime now) {
        Enrollment enrollment = new Enrollment();
        enrollment.setStatus(status);
        enrollment.setSourceType(Enrollment.SourceType.PURCHASE);
        enrollment.setAccessStartDate(now.minusDays(30));
        enrollment.setAccessEndDate(endDate);
        return enrollment;
    }

    private static Product product() {
        Product product = new Product();
        product.setId(7L);
        product.setTitle("Гайд по сну");
        product.setProductType(Product.ProductType.GUIDE);
        product.setPrice(new BigDecimal("990.00"));
        product.setCurrency("KGS");
        return product;
    }

    private static Order productOrder(Order.OrderStatus status) {
        Order order = new Order();
        order.setId(20L);
        order.setUser(user());
        order.setProduct(product());
        order.setStatus(status);
        return order;
    }

    @Test
    void paidProductsAreListedOnceEach() {
        User user = user();
        Product guide = Product.builder().title("Методичка").build();
        guide.setId(7L);
        Product intensive = Product.builder().title("Интенсив").build();
        intensive.setId(8L);
        Order first = Order.builder().product(guide).build();
        Order second = Order.builder().product(intensive).build();
        Order repeat = Order.builder().product(guide).build();
        when(orderRepository.findPaidProductOrders(1L, Order.OrderStatus.PAID)).thenReturn(List.of(first, second, repeat));

        List<Product> products = orderService.getPaidProducts(user);

        assertEquals(List.of(guide, intensive), products);
    }

    @Test
    void guestHasNoPaidProducts() {
        assertTrue(orderService.getPaidProducts(null).isEmpty());
        verifyNoInteractions(orderRepository);
    }

    @Test
    void createForProductMasksUserEmailInLogs(CapturedOutput output) {
        User user = user();
        Product product = product();
        Order saved = productOrder(Order.OrderStatus.PENDING);
        when(productRepository.findByIdAndIsPublishedTrue(7L)).thenReturn(Optional.of(product));
        when(orderRepository.findFirstByUserIdAndProductIdAndStatus(1L, 7L, Order.OrderStatus.PENDING))
                .thenReturn(Optional.empty());
        when(orderRepository.saveAndFlush(any(Order.class))).thenReturn(saved);

        orderService.createForProduct(user, 7L);

        assertTrue(output.getOut().contains("s***@test.local"));
        assertFalse(output.getOut().contains("student@test.local"));
    }
}
