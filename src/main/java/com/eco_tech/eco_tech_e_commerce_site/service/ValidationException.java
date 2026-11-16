package com.eco_tech.eco_tech_e_commerce_site.service;

import java.util.LinkedHashMap;
import java.util.Map;

// Thrown when a form has one or more fields that aren't valid.
// Holds one message per field (the key is the form input's name), so the page
// can put a red border on every bad field and show its message underneath.
// It's still an IllegalArgumentException, and getMessage() is the first problem,
// so code that only wants one message keeps working.
public class ValidationException extends IllegalArgumentException {

    private final Map<String, String> fieldErrors;

    public ValidationException(Map<String, String> fieldErrors) {
        super(fieldErrors.values().iterator().next());
        this.fieldErrors = new LinkedHashMap<>(fieldErrors);
    }

    public Map<String, String> fieldErrors() {
        return fieldErrors;
    }
}
