package org.test.esdp.service;

import org.test.esdp.model.Order;

import java.math.BigDecimal;
import java.util.Map;

public interface FreedomPayService {

    boolean isEnabled();

    String initPayment(Order order);

    boolean isValidCallbackSignature(String scriptName, Map<String, String> params);

    String buildCallbackResponseXml(String status, String description);

    void refund(Order order, BigDecimal amount);
}