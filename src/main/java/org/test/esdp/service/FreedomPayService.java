package org.test.esdp.service;

import org.test.esdp.model.Order;

import java.util.Map;

public interface FreedomPayService {

    boolean isEnabled();

    String initPayment(Order order);

    boolean isValidCallbackSignature(String scriptName, Map<String, String> params);

    String buildCallbackResponseXml(String status, String description);
}