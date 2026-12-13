package org.test.esdp.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.web.server.ResponseStatusException;
import org.test.esdp.config.FreedomPayProperties;
import org.test.esdp.model.Order;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderEventService;
import org.test.esdp.service.OrderService;
import org.test.esdp.service.impl.FreedomPayServiceImpl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = FreedomPayController.class)
@Import(FreedomPayControllerTest.RealSignatureConfig.class)
class FreedomPayControllerTest extends ControllerTestBase {

    private static final String SECRET = "test-secret";
    private static final Pattern RESPONSE_FIELD = Pattern.compile("<(pg_\\w+)>([^<]*)</\\1>");

    @MockitoBean
    private OrderService orderService;
    @MockitoBean
    private OrderEventService orderEventService;

    @TestConfiguration
    static class RealSignatureConfig {

        @Bean
        FreedomPayService freedomPayService() {
            FreedomPayProperties properties = new FreedomPayProperties();
            properties.setEnabled(true);
            properties.setMerchantId("123456");
            properties.setSecretKey(SECRET);
            return new FreedomPayServiceImpl(properties, mock(OrderService.class), "https://brainecology.kg");
        }
    }

    @BeforeEach
    void setUp() {
        when(userService.getByEmail(STUDENT)).thenReturn(user(1L, STUDENT));
    }

    @Test
    void validCallbackMarksPendingOrderPaidAndAnswersSignedOk() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PENDING, "111"));
        when(orderService.markPaid(7L, "555")).thenReturn(true);

        String body = mockMvc.perform(callback(paid("555")))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        assertSignedResponse(body, "ok");
        verify(orderService).markPaid(7L, "555");
        verify(orderService, never()).attachPaymentId(anyLong(), anyString());
    }

    @Test
    void callbackWithWrongSignatureIsRejected() throws Exception {
        Map<String, String> params = paid("555");
        params.put("pg_sig", "0".repeat(32));
        MockHttpServletRequestBuilder request = post("/payments/freedompay/result");
        params.forEach(request::param);

        mockMvc.perform(request)
                .andExpect(status().isBadRequest())
                .andExpect(content().string(containsString("<pg_status>error</pg_status>")));

        verifyNoInteractions(orderService);
    }

    @Test
    void callbackWithChangedAmountIsRejected() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PENDING, null));
        Map<String, String> params = paid("555");
        params.put("pg_amount", "15.00");

        mockMvc.perform(callback(params))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        verify(orderService, never()).markPaid(anyLong(), any());
        verify(orderEventService).recordFailure(eq(7L), anyString());
    }

    @Test
    void callbackWithOtherCurrencyIsRejected() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PENDING, null));
        Map<String, String> params = paid("555");
        params.put("pg_currency", "USD");

        mockMvc.perform(callback(params))
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        verify(orderService, never()).markPaid(anyLong(), any());
    }

    @Test
    void failedPaymentIsLoggedAndAcknowledgedWithoutPayingOrder() throws Exception {
        Map<String, String> params = paid("555");
        params.put("pg_result", "0");
        params.put("pg_failure_description", "Недостаточно средств");

        mockMvc.perform(callback(params))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>ok</pg_status>")));

        verify(orderEventService).recordFailure(eq(7L), contains("Недостаточно средств"));
        verify(orderService, never()).markPaid(anyLong(), any());
        verify(orderService, never()).getOrder(anyLong());
    }

    @Test
    void repeatedCallbackWithSamePaymentIsAcknowledged() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PAID, "555"));

        mockMvc.perform(callback(paid("555")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>ok</pg_status>")));

        verify(orderService, never()).markPaid(anyLong(), any());
        verify(orderEventService, never()).recordFailure(anyLong(), anyString());
    }

    @Test
    void secondPaymentForPaidOrderIsRejectedAndFirstPaymentIsKept() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PAID, "555"));

        mockMvc.perform(callback(paid("777")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        verify(orderService, never()).markPaid(anyLong(), any());
        verify(orderService, never()).attachPaymentId(anyLong(), anyString());
        verify(orderEventService).recordFailure(eq(7L), contains("555"));
    }

    @Test
    void paymentForCancelledOrderIsRejected() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.CANCELLED, "555"));

        mockMvc.perform(callback(paid("555")))
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        verify(orderService, never()).markPaid(anyLong(), any());
        verify(orderEventService).recordFailure(eq(7L), contains("CANCELLED"));
    }

    @Test
    void paymentThatLostRaceToAnotherPaymentIsRejected() throws Exception {
        when(orderService.getOrder(7L))
                .thenReturn(order(Order.OrderStatus.PENDING, null))
                .thenReturn(order(Order.OrderStatus.PAID, "555"));
        when(orderService.markPaid(7L, "777")).thenReturn(false);

        mockMvc.perform(callback(paid("777")))
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));
    }

    @Test
    void paymentForUnknownOrderIsRejected() throws Exception {
        when(orderService.getOrder(7L)).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND));

        mockMvc.perform(callback(paid("555")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("<pg_status>rejected</pg_status>")));

        verify(orderService, never()).markPaid(anyLong(), any());
    }

    @Test
    void guestIsSentToLoginFromSuccessPage() throws Exception {
        mockMvc.perform(get("/payments/freedompay/success/7"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));

        verifyNoInteractions(orderService);
    }

    @Test
    @WithMockUser(username = STUDENT)
    void successPageConfirmsAccessOnlyForPaidOrder() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PAID, "555"));

        mockMvc.perform(get("/payments/freedompay/success/7"))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attribute("paymentSuccess", "cabinet.payment.paid"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void successPageSaysPaymentIsProcessingWhileCallbackHasNotArrived() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PENDING, "555"));

        mockMvc.perform(get("/payments/freedompay/success/7"))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attribute("paymentInfo", "cabinet.payment.processing"))
                .andExpect(flash().attributeCount(1));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void successPageFindsOrderFromGatewayParameters() throws Exception {
        when(orderService.getOrder(7L)).thenReturn(order(Order.OrderStatus.PAID, "555"));

        mockMvc.perform(get("/payments/freedompay/success").param("pg_order_id", "7-1700000000000"))
                .andExpect(flash().attribute("paymentSuccess", "cabinet.payment.paid"));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void successPageShowsNothingForSomeoneElsesOrder() throws Exception {
        Order foreign = order(Order.OrderStatus.PAID, "555");
        foreign.setUser(user(2L, "other@test.local"));
        when(orderService.getOrder(7L)).thenReturn(foreign);

        mockMvc.perform(get("/payments/freedompay/success/7"))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attributeCount(0));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void formsMayRedirectOnlyToSiteAndFreedomPay() throws Exception {
        mockMvc.perform(get("/payments/freedompay/failure"))
                .andExpect(header().string("Content-Security-Policy",
                        containsString("form-action 'self' https://t.me https://*.freedompay.kg https://*.freedompay.kz;")));
    }

    @Test
    @WithMockUser(username = STUDENT)
    void failurePageShowsTranslatedError() throws Exception {
        mockMvc.perform(get("/payments/freedompay/failure"))
                .andExpect(redirectedUrl("/cabinet/orders"))
                .andExpect(flash().attribute("paymentError", "cabinet.payment.failed"));
    }

    private MockHttpServletRequestBuilder callback(Map<String, String> params) {
        Map<String, String> signed = new TreeMap<>(params);
        signed.put("pg_sig", sign(signed));
        MockHttpServletRequestBuilder request = post("/payments/freedompay/result");
        signed.forEach(request::param);
        return request;
    }

    private static Map<String, String> paid(String paymentId) {
        Map<String, String> params = new TreeMap<>();
        params.put("pg_order_id", "7-1700000000000");
        params.put("app_order_id", "7");
        params.put("pg_payment_id", paymentId);
        params.put("pg_amount", "1500.00");
        params.put("pg_currency", "KGS");
        params.put("pg_result", "1");
        params.put("pg_salt", "salt123");
        return params;
    }

    private Order order(Order.OrderStatus status, String paymentId) {
        Order order = Order.builder()
                .user(user(1L, STUDENT))
                .amount(new BigDecimal("1500"))
                .currency("KGS")
                .status(status)
                .paymentId(paymentId)
                .build();
        order.setId(7L);
        return order;
    }

    private static void assertSignedResponse(String xml, String expectedStatus) {
        Map<String, String> fields = new TreeMap<>();
        Matcher matcher = RESPONSE_FIELD.matcher(xml);
        while (matcher.find()) {
            fields.put(matcher.group(1), matcher.group(2));
        }
        assertThat(fields).containsEntry("pg_status", expectedStatus);
        assertThat(fields.get("pg_sig")).isEqualTo(sign(fields));
    }

    private static String sign(Map<String, String> params) {
        StringBuilder value = new StringBuilder("result");
        new TreeMap<>(params).forEach((key, fieldValue) -> {
            if (!"pg_sig".equals(key)) {
                value.append(';').append(fieldValue);
            }
        });
        value.append(';').append(SECRET);
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(value.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
