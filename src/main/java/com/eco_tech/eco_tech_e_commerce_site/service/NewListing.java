package com.eco_tech.eco_tech_e_commerce_site.service;

import java.math.BigDecimal;

// What the seller filled in on the sell form, already turned into numbers where possible
// (anything blank or not a number is null, and ListingService says what's wrong with it).
//
// A phone from our list has a modelId; a phone that isn't has customBrand + customModel instead.
// priceConfirmed is the "list it anyway" tick box shown after a price warning.
public record NewListing(
        Integer modelId,
        String customBrand,
        String customModel,
        Integer storageGb,
        Integer ramGb,
        String colour,
        Integer gradeId,
        Integer battery,
        BigDecimal price,
        String notes,
        boolean priceConfirmed) {

    public boolean isCustomPhone() {
        return modelId == null;
    }
}
