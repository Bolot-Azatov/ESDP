package org.test.esdp.service;

import java.math.BigDecimal;

public interface RefundService {

    Result refund(Long orderId, BigDecimal amount, String reason);

    enum Result {
        DONE,
        NOT_PAID,
        WRONG_AMOUNT,
        PAYMENT_ERROR
    }
}
