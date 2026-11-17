package com.eco_tech.eco_tech_e_commerce_site.service;

import java.math.BigDecimal;

// Thrown when the asking price is over 90% of what the same phone and storage size cost new
// on Amazon UK in 2024. It's only a warning: the seller can tick "list it anyway" and send again.
public class PriceWarningException extends RuntimeException {

    private final BigDecimal referencePrice;

    public PriceWarningException(BigDecimal referencePrice, BigDecimal limit) {
        super("That's more than 90% of what this phone cost new on Amazon UK in 2024 (about £"
                + referencePrice.toPlainString() + "), so most buyers would expect to pay under £"
                + limit.toPlainString() + ". Tick the box below if you still want to list it at this price.");
        this.referencePrice = referencePrice;
    }

    public BigDecimal referencePrice() {
        return referencePrice;
    }
}
