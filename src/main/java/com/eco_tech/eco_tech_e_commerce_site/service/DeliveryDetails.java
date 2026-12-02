package com.eco_tech.eco_tech_e_commerce_site.service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * The delivery details typed into the checkout form, and the rules they have to follow.
 *
 * The page already uses required / maxlength / type="email", but anyone can skip that,
 * so the server checks everything again here before an order is saved or Stripe is called.
 *
 * Every value is trimmed, and the postcode is tidied into capitals ("g1 1aa" -> "G1 1AA").
 */
public record DeliveryDetails(String firstName, String lastName, String address,
                              String town, String postcode, String email) {

    // these match the column sizes in the orders table and the maxlength on checkout.html
    public static final int MAX_NAME = 60;
    public static final int MAX_ADDRESS = 255;
    public static final int MAX_TOWN = 100;
    public static final int MAX_POSTCODE = 20;
    public static final int MAX_EMAIL = 255;

    // letters (any language), spaces, hyphens, apostrophes and full stops, e.g. "Mary-Jane", "O'Neil", "St. John"
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} '’.-]*$");
    // a town needs at least one letter, e.g. "Glasgow", "Stoke-on-Trent"
    private static final Pattern TOWN = Pattern.compile(".*\\p{L}.*");
    // something@something.something with no spaces
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    // a UK postcode, with or without the space, e.g. "G1 1AA", "EH12 9DN", "SW1A1AA"
    private static final Pattern POSTCODE = Pattern.compile("^[A-Z]{1,2}[0-9][A-Z0-9]? ?[0-9][A-Z]{2}$");

    /** Trims everything (null stays null) and puts the postcode in capitals. */
    public static DeliveryDetails of(String firstName, String lastName, String address,
                                     String town, String postcode, String email) {
        String pc = trim(postcode);
        return new DeliveryDetails(trim(firstName), trim(lastName), trim(address), trim(town),
                pc == null ? null : pc.toUpperCase(Locale.UK).replaceAll("\\s+", " "), trim(email));
    }

    /**
     * One message per bad box, keyed by the form input's name. Empty if everything is fine.
     * Each box gets at most one message: missing first, then too long, then the wrong format.
     */
    public Map<String, String> fieldErrors() {
        Map<String, String> errors = new LinkedHashMap<>();
        check(errors, "firstName", firstName, MAX_NAME, "your first name",
                NAME, "Use letters only (hyphens and apostrophes are fine).");
        check(errors, "lastName", lastName, MAX_NAME, "your last name",
                NAME, "Use letters only (hyphens and apostrophes are fine).");
        check(errors, "address", address, MAX_ADDRESS, "your address", null, null);
        check(errors, "town", town, MAX_TOWN, "your town or city",
                TOWN, "Enter the name of your town or city.");
        check(errors, "postcode", postcode, MAX_POSTCODE, "your postcode",
                POSTCODE, "Enter a UK postcode, like G1 1AA.");
        check(errors, "email", email, MAX_EMAIL, "your email address",
                EMAIL, "Enter an email address like name@example.com.");
        return errors;
    }

    /**
     * The short code the checkout page turns into a message at the top of the form:
     * "missing", "too-long" or "invalid" (worst first), or null if everything is fine.
     */
    public String problemCode() {
        Map<String, String> errors = fieldErrors();
        if (errors.isEmpty()) return null;
        if (isAnyBlank()) return "missing";
        if (isAnyTooLong()) return "too-long";
        return "invalid";
    }

    /** What was typed, so the form can be filled back in after a problem. */
    public Map<String, String> asForm() {
        Map<String, String> form = new LinkedHashMap<>();
        form.put("firstName", firstName);
        form.put("lastName", lastName);
        form.put("address", address);
        form.put("town", town);
        form.put("postcode", postcode);
        form.put("email", email);
        return form;
    }

    // ---------- helpers ----------

    private boolean isAnyBlank() {
        for (String v : new String[]{firstName, lastName, address, town, postcode, email}) {
            if (v == null || v.isEmpty()) return true;
        }
        return false;
    }

    private boolean isAnyTooLong() {
        return tooLong(firstName, MAX_NAME) || tooLong(lastName, MAX_NAME) || tooLong(address, MAX_ADDRESS)
                || tooLong(town, MAX_TOWN) || tooLong(postcode, MAX_POSTCODE) || tooLong(email, MAX_EMAIL);
    }

    private static boolean tooLong(String value, int max) {
        return value != null && value.length() > max;
    }

    private static void check(Map<String, String> errors, String field, String value, int max,
                              String what, Pattern format, String formatMessage) {
        if (value == null || value.isEmpty()) {
            errors.put(field, "Enter " + what + ".");
        } else if (value.length() > max) {
            errors.put(field, "This is too long. Use " + max + " characters or fewer.");
        } else if (format != null && !format.matcher(value).matches()) {
            errors.put(field, formatMessage);
        }
    }

    private static String trim(String value) {
        return value == null ? null : value.trim();
    }
}
