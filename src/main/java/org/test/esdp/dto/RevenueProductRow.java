package org.test.esdp.dto;

import lombok.Getter;
import org.test.esdp.model.Product;

import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

@Getter
public class RevenueProductRow {

    private final Long productId;
    private final String productTitle;
    private final Product.ProductType productType;
    private int orders;
    private final Map<String, BigDecimal> amounts = new TreeMap<>();

    public RevenueProductRow(Long productId, String productTitle, Product.ProductType productType) {
        this.productId = productId;
        this.productTitle = productTitle;
        this.productType = productType;
    }

    public void addOrder(BigDecimal amount, String currency) {
        orders++;
        BigDecimal current = amounts.get(currency);
        amounts.put(currency, current == null ? amount : current.add(amount));
    }
}