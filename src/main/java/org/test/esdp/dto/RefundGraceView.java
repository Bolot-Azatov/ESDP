package org.test.esdp.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Подсказка администратору: укладывается ли заявка на возврат в льготные условия оферты —
 * с оплаты прошло не больше graceDays дней и пройдено не больше graceProgressPercent % курса.
 * progressPercent == null, если заказ на продукт, а не на курс: тогда учитываются только дни.
 */
@Getter
@AllArgsConstructor
public class RefundGraceView {

    private final long daysSincePayment;
    private final Integer progressPercent;
    private final int graceDays;
    private final int graceProgressPercent;
    private final boolean daysOk;
    private final boolean progressOk;

    public boolean isWithinGrace() {
        return daysOk && progressOk;
    }
}
