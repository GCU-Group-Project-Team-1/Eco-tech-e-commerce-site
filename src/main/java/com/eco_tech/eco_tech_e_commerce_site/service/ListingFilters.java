package com.eco_tech.eco_tech_e_commerce_site.service;

import java.util.List;

// the optional "Refine results" choices on the browse page.
// null (or an empty list) means "don't filter on this".
public record ListingFilters(List<Integer> gradeIds, Integer minEco, Integer minBattery, Integer storageGb) {

    public ListingFilters {
        gradeIds = gradeIds == null ? List.of() : List.copyOf(gradeIds);
    }

    public static ListingFilters none() {
        return new ListingFilters(List.of(), null, null, null);
    }
}
