package org.test.esdp.controller;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;
import org.test.esdp.model.Category;
import org.test.esdp.model.Course;
import org.test.esdp.model.Enrollment;
import org.test.esdp.model.Order;
import org.test.esdp.model.OrderEvent;
import org.test.esdp.model.User;
import org.test.esdp.repository.CategoryRepository;
import org.test.esdp.repository.CourseRepository;
import org.test.esdp.repository.EnrollmentRepository;
import org.test.esdp.repository.OrderEventRepository;
import org.test.esdp.repository.OrderRepository;
import org.test.esdp.repository.UserRepository;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Сценарии оплаты через уведомление FreedomPay /payments/freedompay/result целиком:
 * настоящий контроллер, сервис заказов, выдача доступа, журнал заказа и журнал платежей PAYMENTS.
 * Реальных ключей FreedomPay нет: подпись считается тестовым ключом по алгоритму FreedomPay.
 * Каждый тест работает в своей транзакции, которая откатывается, и база остаётся чистой.
 */
@SpringBootTest(properties = {
        "freedompay.enabled=true",
        "freedompay.merchant-id=test-merchant",
        "freedompay.secret-key=" + FreedomPayPaymentFlowIntegrationTest.SECRET_KEY,
        "freedompay.testing-mode=true",
        "app.captcha.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class FreedomPayPaymentFlowIntegrationTest {

    static final String SECRET_KEY = "test-secret-key";

    private static final String PAYMENT_ID = "pg-777001";
    private static final String PRICE = "1500.00";
    private static final int ACCESS_DAYS = 30;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CategoryRepository categoryRepository;
    @Autowired
    private CourseRepository courseRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private OrderEventRepository orderEventRepository;
    @Autowired
    private EnrollmentRepository enrollmentRepository;
    @Autowired
    private EntityManager entityManager;

    private final ListAppender<ILoggingEvent> paymentsLog = new ListAppender<>();
    private final Logger paymentsLogger = (Logger) LoggerFactory.getLogger("PAYMENTS");

    private User student;
    private Course course;

    @BeforeEach
    void setUp() {
        paymentsLog.start();
        paymentsLogger.addAppender(paymentsLog);

        String suffix = UUID.randomUUID().toString().substring(0, 8);
        student = userRepository.save(User.builder()
                .firstName("Оплата")
                .lastName("Тест")
                .email("payment-" + suffix + "@test.local")
                .password("not-used")
                .role(User.Role.STUDENT)
                .isActive(true)
                .isEmailVerified(true)
                .build());

        Category category = new Category();
        category.setTitle("Оплата " + suffix);
        category.setCode("payment-test-" + suffix);
        category.setSortOrder(9999);
        category = categoryRepository.save(category);

        course = courseRepository.save(Course.builder()
                .category(category)
                .title("Курс для проверки оплаты " + suffix)
                .description("Курс для автотестов оплаты")
                .price(new BigDecimal(PRICE))
                .currency("KGS")
                .accessDurationDays(ACCESS_DAYS)
                .isPublished(true)
                .sortOrder(9999)
                .build());
    }

    @AfterEach
    void tearDown() {
        paymentsLogger.detachAppender(paymentsLog);
        paymentsLog.stop();
    }

    @Test
    void validNotificationPaysOrderAndGrantsAccess() throws Exception {
        Order order = pendingOrder();

        callback(order, "1", PRICE, "KGS", PAYMENT_ID, true)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>ok</pg_status>")));

        Order paid = reload(order);
        assertEquals(Order.OrderStatus.PAID, paid.getStatus());
        assertEquals(PAYMENT_ID, paid.getPaymentId());
        assertNotNull(paid.getPaidAt());

        Enrollment enrollment = enrollment().orElseThrow();
        assertEquals(Enrollment.Status.ACTIVE, enrollment.getStatus());
        assertEquals(Enrollment.SourceType.PURCHASE, enrollment.getSourceType());
        assertTrue(enrollment.getAccessEndDate().isAfter(LocalDateTime.now().plusDays(ACCESS_DAYS - 1)));

        assertEquals(1, events(order, OrderEvent.Action.PAID));
        assertEquals(1, events(order, OrderEvent.Action.ACCESS_GRANTED));
    }

    @Test
    void declinedPaymentKeepsOrderPendingWithoutAccess() throws Exception {
        Order order = pendingOrder();

        callback(order, "0", PRICE, "KGS", PAYMENT_ID, true)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>ok</pg_status>")));

        Order notPaid = reload(order);
        assertEquals(Order.OrderStatus.PENDING, notPaid.getStatus());
        assertNull(notPaid.getPaymentId());
        assertTrue(enrollment().isEmpty());
        assertEquals(0, events(order, OrderEvent.Action.PAID));
        assertPaymentsLogWarns(order, "pg_result=0");
    }

    @Test
    void repeatedNotificationDoesNotGrantAccessTwice() throws Exception {
        Order order = pendingOrder();
        callback(order, "1", PRICE, "KGS", PAYMENT_ID, true).andExpect(status().isOk());
        LocalDateTime accessEndAfterFirst = enrollment().orElseThrow().getAccessEndDate();

        callback(order, "1", PRICE, "KGS", PAYMENT_ID, true)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>ok</pg_status>")));

        assertEquals(Order.OrderStatus.PAID, reload(order).getStatus());
        assertEquals(accessEndAfterFirst, enrollment().orElseThrow().getAccessEndDate());
        assertEquals(1, events(order, OrderEvent.Action.PAID));
        assertEquals(1, events(order, OrderEvent.Action.ACCESS_GRANTED));
    }

    @Test
    void wrongSignatureIsRejectedAndOrderDoesNotChange() throws Exception {
        Order order = pendingOrder();

        callback(order, "1", PRICE, "KGS", PAYMENT_ID, false)
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("<pg_status>error</pg_status>")));

        Order unchanged = reload(order);
        assertEquals(Order.OrderStatus.PENDING, unchanged.getStatus());
        assertNull(unchanged.getPaymentId());
        assertTrue(enrollment().isEmpty());
        assertEquals(0, orderEventRepository.findByOrderIdOrderByCreatedAtAsc(order.getId()).size());
    }

    @Test
    void wrongAmountDoesNotPayOrderAndIsLogged() throws Exception {
        Order order = pendingOrder();

        callback(order, "1", "15.00", "KGS", PAYMENT_ID, true)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        assertNotPaid(order);
        assertPaymentsLogWarns(order, "Несовпадение суммы или валюты");
    }

    @Test
    void wrongCurrencyDoesNotPayOrderAndIsLogged() throws Exception {
        Order order = pendingOrder();

        callback(order, "1", PRICE, "USD", PAYMENT_ID, true)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        assertNotPaid(order);
        assertPaymentsLogWarns(order, "Несовпадение суммы или валюты");
    }

    @Test
    void cancelledOrderCannotBePaid() throws Exception {
        Order order = orderRepository.save(Order.builder()
                .user(student)
                .course(course)
                .amount(new BigDecimal(PRICE))
                .currency("KGS")
                .status(Order.OrderStatus.CANCELLED)
                .build());

        callback(order, "1", PRICE, "KGS", PAYMENT_ID, true)
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        Order cancelled = reload(order);
        assertEquals(Order.OrderStatus.CANCELLED, cancelled.getStatus());
        assertNull(cancelled.getPaymentId());
        assertTrue(enrollment().isEmpty());
        assertEquals(0, events(order, OrderEvent.Action.PAID));
        assertPaymentsLogWarns(order, "не принят");
    }

    private Order pendingOrder() {
        return orderRepository.save(Order.builder()
                .user(student)
                .course(course)
                .amount(new BigDecimal(PRICE))
                .currency("KGS")
                .status(Order.OrderStatus.PENDING)
                .build());
    }

    // Уведомление в том виде, в каком его присылает FreedomPay на pg_result_url
    private ResultActions callback(Order order, String result, String amount, String currency,
                                   String paymentId, boolean validSignature) throws Exception {
        Map<String, String> params = new TreeMap<>();
        params.put("pg_order_id", order.getId() + "-1");
        params.put("app_order_id", String.valueOf(order.getId()));
        params.put("pg_payment_id", paymentId);
        params.put("pg_amount", amount);
        params.put("pg_currency", currency);
        params.put("pg_result", result);
        params.put("pg_salt", UUID.randomUUID().toString().replace("-", ""));
        if (!"1".equals(result)) {
            params.put("pg_failure_description", "Недостаточно средств");
        }
        params.put("pg_sig", validSignature ? sign("result", params) : "0".repeat(32));

        MockHttpServletRequestBuilder request = post("/payments/freedompay/result");
        params.forEach(request::param);
        ResultActions actions = mockMvc.perform(request);
        entityManager.flush();
        entityManager.clear();
        return actions;
    }

    // Подпись FreedomPay: MD5 от имени скрипта, значений параметров по алфавиту ключей и секретного ключа через «;»
    private String sign(String scriptName, Map<String, String> params) throws Exception {
        StringBuilder source = new StringBuilder(scriptName);
        new TreeMap<>(params).forEach((key, value) -> {
            if (!"pg_sig".equals(key)) {
                source.append(';').append(value);
            }
        });
        source.append(';').append(SECRET_KEY);
        byte[] digest = MessageDigest.getInstance("MD5").digest(source.toString().getBytes(StandardCharsets.UTF_8));
        return HexFormat.of().formatHex(digest);
    }

    private Order reload(Order order) {
        return orderRepository.findById(order.getId()).orElseThrow();
    }

    private Optional<Enrollment> enrollment() {
        return enrollmentRepository.findByUserIdAndCourseId(student.getId(), course.getId());
    }

    private long events(Order order, OrderEvent.Action action) {
        return orderEventRepository.findByOrderIdOrderByCreatedAtAsc(order.getId()).stream()
                .filter(event -> event.getAction() == action)
                .count();
    }

    private void assertNotPaid(Order order) {
        Order notPaid = reload(order);
        assertEquals(Order.OrderStatus.PENDING, notPaid.getStatus());
        assertNull(notPaid.getPaymentId());
        assertTrue(enrollment().isEmpty());
        assertEquals(0, events(order, OrderEvent.Action.PAID));
    }

    private void assertPaymentsLogWarns(Order order, String text) {
        boolean logged = paymentsLog.list.stream().anyMatch(event ->
                event.getLevel() == Level.WARN
                        && event.getFormattedMessage().contains("Заказ #" + order.getId())
                        && event.getFormattedMessage().contains(text));
        assertTrue(logged, "в журнале платежей нет записи «" + text + "» по заказу #" + order.getId()
                + ": " + paymentsLog.list.stream().map(ILoggingEvent::getFormattedMessage).toList());
    }
}
