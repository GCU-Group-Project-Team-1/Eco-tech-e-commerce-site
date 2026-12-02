package com.eco_tech.eco_tech_e_commerce_site.service;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DeliveryDetailsTest {

    // a valid set of details, with one box swapped out if you ask
    private static DeliveryDetails with(String box, String value) {
        String first = "Sam", last = "Lee", address = "1 High Street", town = "Glasgow",
                postcode = "G1 1AA", email = "sam@example.com";
        switch (box == null ? "" : box) {
            case "firstName" -> first = value;
            case "lastName" -> last = value;
            case "address" -> address = value;
            case "town" -> town = value;
            case "postcode" -> postcode = value;
            case "email" -> email = value;
            default -> { }
        }
        return DeliveryDetails.of(first, last, address, town, postcode, email);
    }

    @Test
    void validDetailsHaveNoErrors() {
        DeliveryDetails d = with(null, null);
        assertThat(d.fieldErrors()).isEmpty();
        assertThat(d.problemCode()).isNull();
    }

    @Test
    void everythingIsTrimmedAndThePostcodeIsPutInCapitals() {
        DeliveryDetails d = DeliveryDetails.of("  Sam ", "Lee ", " 1 High Street", "Glasgow ", " g1   1aa ", " sam@example.com ");
        assertThat(d).isEqualTo(new DeliveryDetails("Sam", "Lee", "1 High Street", "Glasgow", "G1 1AA", "sam@example.com"));
    }

    @Test
    void aBlankOrMissingBoxIsMissing() {
        DeliveryDetails d = with("town", "   ");
        assertThat(d.fieldErrors()).containsOnlyKeys("town").containsEntry("town", "Enter your town or city.");
        assertThat(d.problemCode()).isEqualTo("missing");

        assertThat(with("email", null).problemCode()).isEqualTo("missing");
    }

    @Test
    void aBoxOverItsColumnSizeIsTooLong() {
        assertThat(with("address", "a".repeat(256)).problemCode()).isEqualTo("too-long");
        assertThat(with("address", "a".repeat(255)).problemCode()).isNull();
        assertThat(with("firstName", "A".repeat(61)).fieldErrors())
                .containsEntry("firstName", "This is too long. Use 60 characters or fewer.");
    }

    @Test
    void badEmailsAreRejected() {
        for (String bad : new String[]{"sam", "sam@", "sam@example", "@example.com", "sam @example.com", "sam@@example.com"}) {
            assertThat(with("email", bad).fieldErrors()).as(bad)
                    .containsEntry("email", "Enter an email address like name@example.com.");
        }
        assertThat(with("email", "sam.lee+shop@mail.example.co.uk").fieldErrors()).isEmpty();
    }

    @Test
    void badPostcodesAreRejected() {
        for (String bad : new String[]{"12345", "G1", "GLASGOW", "G1 1A", "G11 AA1"}) {
            assertThat(with("postcode", bad).fieldErrors()).as(bad)
                    .containsEntry("postcode", "Enter a UK postcode, like G1 1AA.");
            assertThat(with("postcode", bad).problemCode()).as(bad).isEqualTo("invalid");
        }
    }

    @Test
    void realUkPostcodeShapesAreAccepted() {
        for (String good : new String[]{"G1 1AA", "EH12 9DN", "SW1A 1AA", "M1 1AE", "B33 8TH", "sw1a1aa"}) {
            assertThat(with("postcode", good).fieldErrors()).as(good).isEmpty();
        }
    }

    @Test
    void namesAreLettersOnly() {
        assertThat(with("firstName", "Sam3").fieldErrors()).containsKey("firstName");
        assertThat(with("lastName", "<script>").fieldErrors()).containsKey("lastName");
        for (String good : new String[]{"Mary-Jane", "O'Neil", "St. John", "Zoë", "Van der Berg"}) {
            assertThat(with("lastName", good).fieldErrors()).as(good).isEmpty();
        }
    }

    @Test
    void aTownNeedsALetter() {
        assertThat(with("town", "1234").fieldErrors()).containsEntry("town", "Enter the name of your town or city.");
        assertThat(with("town", "Stoke-on-Trent").fieldErrors()).isEmpty();
    }

    @Test
    void missingBeatsTooLongBeatsInvalid() {
        DeliveryDetails d = DeliveryDetails.of("", "L".repeat(61), "1 High Street", "Glasgow", "nope", "sam@example.com");
        assertThat(d.fieldErrors()).containsOnlyKeys("firstName", "lastName", "postcode");
        assertThat(d.problemCode()).isEqualTo("missing");
    }

    @Test
    void asFormGivesBackWhatWasTyped() {
        assertThat(with("email", " oops ").asForm())
                .containsEntry("email", "oops")
                .containsEntry("postcode", "G1 1AA");
    }
}
