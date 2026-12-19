package org.test.esdp.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.test.esdp.config.FreedomPayProperties;
import org.test.esdp.model.Order;
import org.test.esdp.model.User;
import org.test.esdp.service.FreedomPayService;
import org.test.esdp.service.OrderService;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.HexFormat;
import java.util.Map;
import java.util.TreeMap;

@Service
@Slf4j
public class FreedomPayServiceImpl implements FreedomPayService {

    private static final String INIT_SCRIPT = "init_payment.php";
    private static final String REVOKE_SCRIPT = "revoke";
    private static final String SALT_CHARS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final FreedomPayProperties properties;
    private final OrderService orderService;
    private final RestClient restClient;
    private final String baseUrl;

    public FreedomPayServiceImpl(
            FreedomPayProperties properties,
            OrderService orderService,
            @Value("${app.base-url}") String baseUrl
    ) {
        this.properties = properties;
        this.orderService = orderService;
        this.baseUrl = baseUrl.replaceAll("/+$", "");

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(10));
        factory.setReadTimeout(Duration.ofSeconds(15));

        this.restClient = RestClient.builder()
                .baseUrl(properties.getApiUrl().replaceAll("/+$", ""))
                .requestFactory(factory)
                .build();
    }

    @Override
    public boolean isEnabled() {
        return properties.isEnabled()
                && properties.getMerchantId() != null && !properties.getMerchantId().isBlank()
                && properties.getSecretKey() != null && !properties.getSecretKey().isBlank();
    }

    @Override
    public String initPayment(Order order) {
        if (!isEnabled()) {
            throw new IllegalStateException("FreedomPay не настроен");
        }

        User user = order.getUser();
        String description = buildDescription(order);

        // Уникальный pg_order_id на каждую попытку оплаты защищает от ошибки 99081 при повторной оплате PENDING-заказа
        String pgOrderId = order.getId() + "-" + System.currentTimeMillis();

        Map<String, String> params = new TreeMap<>();
        params.put("pg_merchant_id", properties.getMerchantId().trim());
        params.put("pg_order_id", pgOrderId);
        params.put("pg_amount", order.getAmount().setScale(2, RoundingMode.HALF_UP).toPlainString());
        params.put("pg_currency", order.getCurrency());
        params.put("pg_description", description);
        params.put("pg_result_url", baseUrl + "/payments/freedompay/result");
        params.put("pg_request_method", "POST");
        params.put("pg_success_url", baseUrl + "/payments/freedompay/success/" + order.getId());
        params.put("pg_success_url_method", "GET");
        params.put("pg_failure_url", baseUrl + "/payments/freedompay/failure");
        params.put("pg_failure_url_method", "GET");
        params.put("pg_user_id", String.valueOf(user.getId()));
        params.put("pg_user_contact_email", user.getEmail());
        params.put("pg_language", "en".equalsIgnoreCase(user.getLanguage()) ? "en" : "ru");
        params.put("pg_salt", randomSalt(16));
        // Свой параметр без префикса pg_ — FreedomPay вернёт его в pg_result_url без изменений
        params.put("app_order_id", String.valueOf(order.getId()));

        if (user.getPhone() != null && !user.getPhone().isBlank()) {
            params.put("pg_user_phone", user.getPhone().trim());
        }
        if (properties.isTestingMode()) {
            params.put("pg_testing_mode", "1");
        }

        params.put("pg_sig", sign(INIT_SCRIPT, params));

        MultiValueMap<String, String> formBody = new LinkedMultiValueMap<>();
        params.forEach(formBody::add);

        String responseXml = restClient.post()
                .uri("/" + INIT_SCRIPT)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formBody)
                .retrieve()
                .body(String.class);

        Map<String, String> response = parseFlatXml(responseXml);
        String status = response.get("pg_status");
        if (!"ok".equalsIgnoreCase(status)) {
            String code = response.getOrDefault("pg_error_code", "unknown");
            String err = response.getOrDefault("pg_error_description", "Ошибка инициализации платежа");
            log.warn("FreedomPay отклонил создание платежа по заказу #{}: [{}] {}", order.getId(), code, err);
            throw new IllegalStateException("FreedomPay error [" + code + "]: " + err);
        }

        if (!isValidCallbackSignature(INIT_SCRIPT, response)) {
            log.error("Некорректная подпись ответа FreedomPay при init_payment для заказа #{}", order.getId());
            throw new IllegalStateException("Некорректная подпись ответа FreedomPay");
        }

        String paymentId = response.get("pg_payment_id");
        String redirectUrl = response.get("pg_redirect_url");
        if (redirectUrl == null || redirectUrl.isBlank()) {
            throw new IllegalStateException("FreedomPay не вернул pg_redirect_url");
        }

        if (paymentId != null && !paymentId.isBlank()) {
            orderService.attachPaymentId(order.getId(), paymentId);
        }

        log.info("FreedomPay создал платёж pg_payment_id={} для заказа #{}", paymentId, order.getId());
        return redirectUrl;
    }

    @Override
    public boolean isValidCallbackSignature(String scriptName, Map<String, String> params) {
        if (params == null || !isEnabled()) {
            return false;
        }
        String receivedSig = params.get("pg_sig");
        if (receivedSig == null || receivedSig.isBlank()) {
            return false;
        }
        String expectedSig = sign(scriptName, params);
        return MessageDigest.isEqual(
                expectedSig.getBytes(StandardCharsets.UTF_8),
                receivedSig.trim().toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }

    @Override
    public String buildCallbackResponseXml(String status, String description) {
        String salt = randomSalt(16);
        Map<String, String> params = new TreeMap<>();
        params.put("pg_status", status);
        params.put("pg_description", description);
        params.put("pg_salt", salt);
        String sig = sign("result", params);

        return "<?xml version=\"1.0\" encoding=\"utf-8\"?>\n"
                + "<response>\n"
                + "  <pg_status>" + escapeXml(status) + "</pg_status>\n"
                + "  <pg_description>" + escapeXml(description) + "</pg_description>\n"
                + "  <pg_salt>" + salt + "</pg_salt>\n"
                + "  <pg_sig>" + sig + "</pg_sig>\n"
                + "</response>";
    }

    @Override
    public void refund(Order order, BigDecimal amount) {
        if (!isEnabled()) {
            throw new IllegalStateException("FreedomPay не настроен");
        }
        if (order.getPaymentId() == null || order.getPaymentId().isBlank()) {
            throw new IllegalStateException("У заказа нет номера платежа FreedomPay");
        }

        Map<String, String> params = new TreeMap<>();
        params.put("pg_merchant_id", properties.getMerchantId().trim());
        params.put("pg_payment_id", order.getPaymentId().trim());
        params.put("pg_refund_amount", amount.setScale(2, RoundingMode.HALF_UP).toPlainString());
        params.put("pg_salt", randomSalt(16));
        params.put("pg_sig", sign(REVOKE_SCRIPT, params));

        MultiValueMap<String, String> formBody = new LinkedMultiValueMap<>();
        params.forEach(formBody::add);

        String responseXml = restClient.post()
                .uri("/" + REVOKE_SCRIPT)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(formBody)
                .retrieve()
                .body(String.class);

        Map<String, String> response = parseFlatXml(responseXml);
        String status = response.get("pg_status");
        if (!"ok".equalsIgnoreCase(status)) {
            String code = response.get("pg_failure_code");
            String error = response.get("pg_failure_description");
            if (code == null) {
                code = response.getOrDefault("pg_error_code", "unknown");
                error = response.getOrDefault("pg_error_description", "Ошибка возврата");
            }
            log.warn("FreedomPay отклонил возврат по заказу #{}: [{}] {}", order.getId(), code, error);
            throw new IllegalStateException("FreedomPay error [" + code + "]: " + error);
        }

        if (!isValidCallbackSignature(REVOKE_SCRIPT, response)) {
            log.error("Некорректная подпись ответа FreedomPay при возврате по заказу #{}", order.getId());
            throw new IllegalStateException("Некорректная подпись ответа FreedomPay");
        }

        log.info("FreedomPay принял возврат {} по заказу #{}, pg_revoke_payment_id={}",
                amount, order.getId(), response.get("pg_revoke_payment_id"));
    }

    private String sign(String scriptName, Map<String, String> params) {
        TreeMap<String, String> sorted = new TreeMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (!"pg_sig".equals(entry.getKey())) {
                sorted.put(entry.getKey(), entry.getValue() == null ? "" : entry.getValue());
            }
        }

        StringBuilder sb = new StringBuilder(scriptName);
        for (String value : sorted.values()) {
            sb.append(';').append(value);
        }
        sb.append(';').append(properties.getSecretKey().trim());

        try {
            byte[] digest = MessageDigest.getInstance("MD5")
                    .digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private Map<String, String> parseFlatXml(String xml) {
        if (xml == null || xml.isBlank()) {
            throw new IllegalStateException("Пустой ответ от FreedomPay");
        }
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setXIncludeAware(false);
            factory.setExpandEntityReferences(false);

            Document doc = factory.newDocumentBuilder().parse(new InputSource(new StringReader(xml)));
            Element root = doc.getDocumentElement();
            NodeList children = root.getChildNodes();

            Map<String, String> result = new TreeMap<>();
            for (int i = 0; i < children.getLength(); i++) {
                Node node = children.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    result.put(node.getNodeName(), node.getTextContent());
                }
            }
            return result;
        } catch (Exception e) {
            throw new IllegalStateException("Не удалось разобрать XML-ответ FreedomPay", e);
        }
    }

    private String buildDescription(Order order) {
        String title = order.getCourse() != null
                ? "Оплата курса: " + order.getCourse().getTitle()
                : "Оплата продукта: " + order.getProduct().getTitle();
        return title.length() > 250 ? title.substring(0, 250) : title;
    }

    private String randomSalt(int length) {
        StringBuilder sb = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            sb.append(SALT_CHARS.charAt(RANDOM.nextInt(SALT_CHARS.length())));
        }
        return sb.toString();
    }

    private String escapeXml(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}