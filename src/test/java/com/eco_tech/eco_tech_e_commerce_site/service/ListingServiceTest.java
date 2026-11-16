package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import com.eco_tech.eco_tech_e_commerce_site.model.ConditionGrade;
import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.PhoneModel;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ListingServiceTest {

    private final ListingService service = new ListingService();

    // a row shaped like what the big listing query returns
    private static Map<String, Object> listingRow() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("listing_id", 5);
        r.put("seller_id", 2);
        r.put("price", new BigDecimal("329.00"));
        r.put("colour", "Midnight");
        r.put("storage_gb", 128);
        r.put("battery_health_pct", 89);
        r.put("notes", "Good phone");
        r.put("status", "active");
        r.put("created_at", Timestamp.valueOf("2026-10-24 07:09:06"));
        r.put("model_id", 3);
        r.put("brand", "Apple");
        r.put("model_name", "iPhone 13");
        r.put("grade_id", 2);
        r.put("grade_name", "Very good");
        r.put("grade_points", new BigDecimal("86.0"));
        r.put("total_pts", new BigDecimal("88"));
        r.put("battery_pts", new BigDecimal("20"));
        r.put("condition_pts", new BigDecimal("30.0"));
        r.put("packaging_pts", 5);
        r.put("charger_pts", 5);
        return r;
    }

    private static Map<String, Object> specsRow() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("os", "iOS 15");
        r.put("display_size_in", new BigDecimal("6.1"));
        r.put("display_type", "OLED");
        r.put("chipset", "Apple A15");
        r.put("ram_options", "4GB");
        r.put("battery_mah", 3240);
        r.put("weight_g", new BigDecimal("174.0"));
        r.put("repairability_index", new BigDecimal("7.0"));
        r.put("energy_class", "A");
        r.put("nfc", true);
        return r;
    }

    private static Map<String, Object> row(String key, Object value) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put(key, value);
        return r;
    }

    // ---------- search ----------

    @Test
    void searchTurnsARowIntoAFullListing() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(listingRow()) : null);

        List<Listing> result;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            result = service.search(null, null, null, null);
        }

        assertThat(result).hasSize(1);
        Listing listing = result.get(0);
        assertThat(listing.getId()).isEqualTo(5);
        assertThat(listing.getPrice()).isEqualByComparingTo("329.00");
        assertThat(listing.getStatus()).isEqualTo(Listing.Status.active);
        assertThat(listing.getSeller().getId()).isEqualTo(2);
        assertThat(listing.getModel().getBrand()).isEqualTo("Apple");
        assertThat(listing.getModel().getModelName()).isEqualTo("iPhone 13");
        assertThat(listing.getGrade().getName()).isEqualTo("Very good");
        assertThat(listing.getGrade().getPoints()).isEqualByComparingTo("86.0");
        assertThat(listing.getScore().getTotalPts()).isEqualTo(88);
        assertThat(listing.getScore().getBatteryPts()).isEqualTo(20);
    }

    @Test
    void searchLeavesTheScoreEmptyWhenThereIsNoScoreRow() {
        Map<String, Object> noScore = listingRow();
        noScore.put("total_pts", null);
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(noScore) : null);

        List<Listing> result;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            result = service.search(null, null, null, null);
        }

        assertThat(result.get(0).getScore()).isNull();
    }

    @Test
    void searchAddsAFilterForEachThingTheUserFilledIn() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search("  Pixel ", "Google", new BigDecimal("300"), null);
        }

        FakeDb.Call query = fake.calls("query").get(0);
        assertThat(query.sql()).contains("pl.status = 'active'", "LIKE ?", "pm.brand = ?", "pl.price <= ?");
        // sql, then two like patterns, the brand, the max price
        assertThat(query.args()).hasSize(5);
        assertThat(query.arg(1)).isEqualTo("%pixel%");
        assertThat(query.arg(2)).isEqualTo("%pixel%");
        assertThat(query.arg(3)).isEqualTo("Google");
        assertThat(query.arg(4)).isEqualTo(new BigDecimal("300"));
    }

    @Test
    void searchWithBlankFiltersOnlyLooksForActiveListings() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search("   ", "", null, null);
        }

        FakeDb.Call query = fake.calls("query").get(0);
        assertThat(query.sql()).contains("pl.status = 'active'")
                .doesNotContain("LIKE").doesNotContain("pm.brand = ?").doesNotContain("pl.price <=");
        assertThat(query.args()).hasSize(1);   // just the sql, no parameters
    }

    // ---------- sorting ----------

    // runs a search with only the sort set, and hands back the query that was sent
    private FakeDb.Call queryForSort(String sort) {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);
        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search(null, null, null, sort);
        }
        return fake.calls("query").get(0);
    }

    @Test
    void noSortMeansNewestFirst() {
        assertThat(queryForSort(null).sql()).contains("ORDER BY pl.listing_id DESC");
    }

    @Test
    void aBlankSortMeansNewestFirst() {
        assertThat(queryForSort("").sql()).contains("ORDER BY pl.listing_id DESC");
    }

    @Test
    void priceLowSortsCheapestFirst() {
        assertThat(queryForSort("price-low").sql()).contains("ORDER BY pl.price ASC");
    }

    @Test
    void priceHighSortsMostExpensiveFirst() {
        assertThat(queryForSort("price-high").sql()).contains("ORDER BY pl.price DESC");
    }

    @Test
    void ecoSortsHighestScoreFirst() {
        assertThat(queryForSort("eco").sql()).contains("ORDER BY ls.total_pts DESC");
    }

    @Test
    void anUnknownSortFallsBackToNewestFirst() {
        assertThat(queryForSort("bogus").sql())
                .contains("ORDER BY pl.listing_id DESC")
                .doesNotContain("bogus");
    }

    @Test
    void aSortWithSqlInItNeverReachesTheQuery() {
        assertThat(queryForSort("price-low; DROP TABLE users").sql())
                .doesNotContain("DROP")
                .contains("ORDER BY pl.listing_id DESC");
    }

    @Test
    void sortingAddsNoQueryParameters() {
        assertThat(queryForSort("price-low").args()).hasSize(1);   // just the sql
    }

    @Test
    void sortingWorksTogetherWithTheFilters() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search("pixel", "Google", new BigDecimal("300"), "price-high");
        }

        String sql = fake.calls("query").get(0).sql();
        assertThat(sql).contains("LIKE ?", "pm.brand = ?", "pl.price <= ?", "ORDER BY pl.price DESC");
        assertThat(sql.indexOf("ORDER BY")).isGreaterThan(sql.indexOf("pl.price <= ?"));
    }

    // ---------- find by seller ----------

    @Test
    void findBySellerAsksForThatSellersListingsExceptWithdrawnOnes() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(listingRow()) : null);

        List<Listing> result;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            result = service.findBySeller(2);
        }

        assertThat(result).hasSize(1);
        FakeDb.Call query = fake.calls("query").get(0);
        assertThat(query.sql()).contains("pl.seller_id = ?").contains("<> 'withdrawn'");
        assertThat(query.arg(1)).isEqualTo(2);
    }

    // ---------- get by id ----------

    @Test
    void getByIdAlsoLoadsTheSellerNameAndThePhoneSpecs() {
        FakeDb fake = new FakeDb().respond(call -> {
            if (!call.method().equals("query")) return null;
            if (call.sql().contains("FROM users")) return List.of(row("display_name", "Jamie"));
            if (call.sql().contains("FROM phone_model")) return List.of(specsRow());
            return List.of(listingRow());
        });

        Listing listing;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            listing = service.getById(5);
        }

        assertThat(listing.getSeller().getDisplayName()).isEqualTo("Jamie");
        PhoneModel model = listing.getModel();
        assertThat(model.getOs()).isEqualTo("iOS 15");
        assertThat(model.getChipset()).isEqualTo("Apple A15");
        assertThat(model.getBatteryMah()).isEqualTo(3240);
        assertThat(model.getEnergyClass()).isEqualTo("A");
        assertThat(model.isNfc()).isTrue();
    }

    @Test
    void getByIdThrowsWhenTheListingDoesNotExist() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.getById(999))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("No listing");
        }
    }

    // ---------- dropdown lists for the sell form ----------

    @Test
    void allModelsBuildsPhoneModelsFromTheRows() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("model_id", 3);
        m.put("brand", "Apple");
        m.put("model_name", "iPhone 13");
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(m) : null);

        List<PhoneModel> models;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            models = service.allModels();
        }

        assertThat(models).hasSize(1);
        assertThat(models.get(0).getId()).isEqualTo(3);
        assertThat(models.get(0).getBrand()).isEqualTo("Apple");
        assertThat(models.get(0).getModelName()).isEqualTo("iPhone 13");
    }

    @Test
    void allGradesBuildsConditionGradesFromTheRows() {
        Map<String, Object> g = new LinkedHashMap<>();
        g.put("grade_id", 2);
        g.put("name", "Very good");
        g.put("points", new BigDecimal("86.0"));
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(g) : null);

        List<ConditionGrade> grades;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            grades = service.allGrades();
        }

        assertThat(grades).hasSize(1);
        assertThat(grades.get(0).getName()).isEqualTo("Very good");
        assertThat(grades.get(0).getPoints()).isEqualByComparingTo("86.0");
    }

    // ---------- creating a listing ----------

    @Test
    void createRejectsABlankColour() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "  ", 90, new BigDecimal("100"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("colour");
    }

    @Test
    void createRejectsAMissingStorageSize() {
        assertThatThrownBy(() -> service.create(1, 1, 1, null, "Blue", 90, new BigDecimal("100"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("storage");
    }

    @Test
    void createRejectsBatteryHealthOutsideOneToHundred() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 0, new BigDecimal("100"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Battery");
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 101, new BigDecimal("100"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Battery");
    }

    @Test
    void createRejectsAPriceOfZeroOrLess() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 90, BigDecimal.ZERO, null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("price");
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 90, new BigDecimal("-5"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("price");
    }

    @Test
    void createSavesTheListingThenPublishesIt() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("query") ? List.of(row("listing_id", 11)) : null);

        Integer id;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            id = service.create(2, 3, 2, 128, " Blue ", 90, new BigDecimal("199.99"), " Nice phone ");
        }

        assertThat(id).isEqualTo(11);
        assertThat(fake.calls("createListing").get(0).args())
                .containsExactly(2, 3, 2, 199.99, "Blue", 128, 90);
        assertThat(Arrays.asList(fake.calls("updateListingNotes").get(0).args()))
                .containsExactly(11, "Nice phone");
        assertThat(Arrays.asList(fake.calls("updateListingStatus").get(0).args()))
                .containsExactly(11, "active");
    }

    @Test
    void createSkipsTheNotesWhenThereAreNone() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("query") ? List.of(row("listing_id", 11)) : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, 3, 2, 128, "Blue", 90, new BigDecimal("199.99"), "   ");
        }

        assertThat(fake.calls("updateListingNotes")).isEmpty();
        assertThat(fake.calls("updateListingStatus")).hasSize(1);
    }

    @Test
    void createRejectsAColourOver30Characters() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "x".repeat(31), 90, new BigDecimal("100"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("colour");
    }

    @Test
    void createRejectsAStorageSizeThatIsNotOnTheForm() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 100, "Blue", 90, new BigDecimal("100"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("storage");
    }

    @Test
    void createRejectsAPriceTooBigForTheDatabase() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 90, new BigDecimal("100000000"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("price");
    }

    @Test
    void createRejectsFractionsOfAPenny() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 90, new BigDecimal("199.999"), null))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("price");
    }

    @Test
    void createAcceptsAPriceWrittenWithExtraZeros() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("query") ? List.of(row("listing_id", 11)) : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, 3, 2, 128, "Blue", 90, new BigDecimal("199.9900"), null);
        }

        assertThat(fake.calls("createListing")).hasSize(1);
    }

    @Test
    void createRejectsADescriptionOver2000Characters() {
        assertThatThrownBy(() -> service.create(1, 1, 1, 128, "Blue", 90, new BigDecimal("100"), "x".repeat(2001)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("description");
    }

    @Test
    void createRejectsAPhoneModelThatDoesNotExist() {
        FakeDb fake = new FakeDb();   // every query comes back empty

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, 999, 2, 128, "Blue", 90, new BigDecimal("100"), null))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("phone");
        }

        assertThat(fake.calls("createListing")).isEmpty();
    }

    @Test
    void createRejectsAConditionThatDoesNotExist() {
        // the phone model is found, the condition grade isn't
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("query") && call.sql().contains("phone_model") ? List.of(row("model_id", 3)) : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, 3, 999, 128, "Blue", 90, new BigDecimal("100"), null))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("condition");
        }

        assertThat(fake.calls("createListing")).isEmpty();
    }

    @Test
    void createReportsEveryBadFieldAtOnce() {
        assertThatThrownBy(() -> service.create(1, null, 1, 100, " ", 0, new BigDecimal("1.234"), null))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                        .containsOnlyKeys("modelId", "storageGb", "colour", "battery", "price"));
    }

    // ---------- withdrawing and buying ----------

    @Test
    void withdrawWorksWhenOneRowChanged() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("executeUpdate") ? 1 : null);

        boolean result;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            result = service.withdraw(5, 2);
        }

        assertThat(result).isTrue();
        FakeDb.Call update = fake.calls("executeUpdate").get(0);
        assertThat(update.sql()).contains("'withdrawn'").contains("seller_id = ?").contains("'draft', 'active'");
        assertThat(update.arg(1)).isEqualTo(5);
        assertThat(update.arg(2)).isEqualTo(2);
    }

    @Test
    void withdrawFailsWhenNothingChanged() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("executeUpdate") ? 0 : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(service.withdraw(5, 3)).isFalse();
        }
    }

    @Test
    void buyOnlyWorksOnActiveListingsAndNotForTheSeller() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("executeUpdate") ? 1 : null);

        boolean result;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            result = service.buy(5, 9);
        }

        assertThat(result).isTrue();
        FakeDb.Call update = fake.calls("executeUpdate").get(0);
        assertThat(update.sql()).contains("'sold'").contains("status = 'active'").contains("seller_id <> ?");
        assertThat(update.arg(1)).isEqualTo(5);
        assertThat(update.arg(2)).isEqualTo(9);
    }

    @Test
    void buyFailsWhenSomeoneElseGotThereFirst() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("executeUpdate") ? 0 : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(service.buy(5, 9)).isFalse();
        }
    }
}
