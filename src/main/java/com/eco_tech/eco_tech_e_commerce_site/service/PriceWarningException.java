package com.eco_tech.eco_tech_e_commerce_site.service;

import java.math.BigDecimal;

// Thrown when the asking price is over 90% of what the same phone cost new in 2024
// (see migrations 004 and 005). It's only a warning: the seller can tick "list it anyway" and send again.
public class PriceWarningException extends RuntimeException {

    private final BigDecimal referencePrice;

    // source is where the price came from ("Amazon UK", "Amazon DE", "median of 3 shops"),
    // priceForGb is set when the price is for a different storage size than the seller chose
    public PriceWarningException(BigDecimal referencePrice, BigDecimal limit, String source, Integer priceForGb) {
        super("That's more than 90% of what this phone cost new in 2024 (about £" + referencePrice.toPlainString()
                + describe(source, priceForGb) + "), so most buyers would expect to pay under £"
                + limit.toPlainString() + ". Tick the box below if you still want to list it at this price.");
        this.referencePrice = referencePrice;
    }

    public PriceWarningException(BigDecimal referencePrice, BigDecimal limit) {
        this(referencePrice, limit, "Amazon UK", null);
    }

    public BigDecimal referencePrice() {
        return referencePrice;
    }

    // " on Amazon UK" / ", the median of 3 shops" plus " for the 256GB model" when it's another size
    private static String describe(String source, Integer priceForGb) {
        String text = "";
        if (source != null && !source.isBlank()) {
            text = source.startsWith("median") ? ", the " + source : " on " + source;
        }
        if (priceForGb != null) text += ", for the " + priceForGb + "GB model";
        return text;
    }
}
