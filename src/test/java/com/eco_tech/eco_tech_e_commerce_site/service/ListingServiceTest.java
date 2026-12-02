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
        assertThat(query.sql()).contains("pl.status = 'active'", "LIKE ?",
                "COALESCE(pm.brand, pl.custom_brand) = ?", "pl.price <= ?");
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
                .doesNotContain("LIKE").doesNotContain("custom_brand) = ?").doesNotContain("pl.price <=");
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
        assertThat(sql).contains("LIKE ?", "COALESCE(pm.brand, pl.custom_brand) = ?", "pl.price <= ?", "ORDER BY pl.price DESC");
        assertThat(sql.indexOf("ORDER BY")).isGreaterThan(sql.indexOf("pl.price <= ?"));
    }

    // ---------- refine results filters ----------

    // runs a search with only the filters set, and hands back the query that was sent
    private FakeDb.Call queryForFilters(ListingFilters filters) {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);
        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search(null, null, null, null, filters);
        }
        return fake.calls("query").get(0);
    }

    @Test
    void noFiltersAddNothingToTheQuery() {
        FakeDb.Call query = queryForFilters(ListingFilters.none());
        assertThat(query.sql()).doesNotContain("grade_id IN")
                .doesNotContain("total_pts >=")
                .doesNotContain("battery_health_pct >=")
                .doesNotContain("storage_gb =");
        assertThat(query.args()).hasSize(1);   // just the sql
    }

    @Test
    void theFourArgumentSearchStillWorksWithNoFilters() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);
        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search(null, null, null, null);
        }
        assertThat(fake.calls("query").get(0).sql()).doesNotContain("grade_id IN");
    }

    @Test
    void aNullFilterObjectIsTreatedAsNoFilters() {
        assertThat(queryForFilters(null).args()).hasSize(1);
    }

    @Test
    void tickedConditionsBecomeOnePlaceholderEach() {
        FakeDb.Call query = queryForFilters(new ListingFilters(List.of(1, 2), null, null, null));
        assertThat(query.sql()).contains("pl.grade_id IN (?, ?)");
        assertThat(query.arg(1)).isEqualTo(1);
        assertThat(query.arg(2)).isEqualTo(2);
    }

    @Test
    void ecoBatteryAndStorageAreSentAsParameters() {
        FakeDb.Call query = queryForFilters(new ListingFilters(List.of(), 75, 90, 128));
        assertThat(query.sql()).contains("ls.total_pts >= ?", "pl.battery_health_pct >= ?", "pl.storage_gb = ?");
        assertThat(Arrays.asList(query.args()).subList(1, 4)).containsExactly(75, 90, 128);
    }

    @Test
    void filtersComeBeforeTheSort() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);
        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search(null, null, null, "price-low", new ListingFilters(List.of(), 60, null, null));
        }
        String sql = fake.calls("query").get(0).sql();
        assertThat(sql).contains("ORDER BY pl.price ASC");
        assertThat(sql.indexOf("ls.total_pts >= ?")).isLessThan(sql.indexOf("ORDER BY"));
    }

    @Test
    void filtersWorkTogetherWithTheSearchBox() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of() : null);
        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.search("pixel", "Google", new BigDecimal("300"), null,
                    new ListingFilters(List.of(3), 60, null, 256));
        }
        FakeDb.Call query = fake.calls("query").get(0);
        // sql, two like patterns, brand, max price, grade, eco, storage
        assertThat(query.args()).hasSize(8);
        assertThat(Arrays.asList(query.args()).subList(5, 8)).containsExactly(3, 60, 256);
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

    @Test
    void storageSizesComeFromTheListingsSoOtherSizesAreIncluded() {
        Map<String, Object> a = new LinkedHashMap<>();
        a.put("storage_gb", 64);
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("storage_gb", 200);
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(a, b) : null);

        List<Integer> sizes;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            sizes = service.storageSizes();
        }

        assertThat(sizes).containsExactly(64, 200);
        assertThat(fake.calls("query").get(0).sql())
                .contains("DISTINCT storage_gb")
                .contains("status = 'active'");
    }
    // ---------- phones the seller typed in themselves ----------

    @Test
    void aListingForAPhoneNotInOurListUsesTheTypedInName() {
        Map<String, Object> r = listingRow();
        r.put("model_id", null);
        r.put("brand", null);
        r.put("model_name", null);
        r.put("custom_brand", "Sony");
        r.put("custom_model", "Xperia 5 V");
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(r) : null);

        Listing listing;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            listing = service.search(null, null, null, null).get(0);
        }

        assertThat(listing.isCustomPhone()).isTrue();
        assertThat(listing.getModel().getId()).isNull();
        assertThat(listing.getModel().getBrand()).isEqualTo("Sony");
        assertThat(listing.getModel().getModelName()).isEqualTo("Xperia 5 V");
        assertThat(listing.getModel().getImageUrl()).isNull();
    }

    @Test
    void getByIdDoesNotLookUpSpecsForAPhoneNotInOurList() {
        Map<String, Object> r = listingRow();
        r.put("model_id", null);
        r.put("custom_brand", "Sony");
        r.put("custom_model", "Xperia 5 V");
        FakeDb fake = new FakeDb().respond(call -> {
            if (!call.method().equals("query")) return null;
            if (call.sql().contains("FROM users")) return List.of(row("display_name", "Jamie"));
            return List.of(r);
        });

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.getById(5);
        }

        assertThat(fake.calls("query")).noneMatch(c -> c.sql().contains("FROM phone_model"));
    }

    @Test
    void getModelReturnsThePhoneWithItsOptions() {
        FakeDb fake = new FakeDb().respond(call -> call.method().equals("query") ? List.of(modelRow()) : null);

        PhoneModel model;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            model = service.getModel(3);
        }

        assertThat(model.getColourList()).containsExactly("Midnight", "Starlight", "Pink");
        assertThat(model.getRamList()).containsExactly(4);
        assertThat(model.getStorageList()).containsExactly(128, 256, 512);
    }

    @Test
    void getModelReturnsNullForAnUnknownPhone() {
        FakeDb fake = new FakeDb();   // every query comes back empty

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(service.getModel(999)).isNull();
            assertThat(service.getModel(null)).isNull();
        }
    }

    // ---------- creating a listing: checks that don't need the database ----------

    // an iPhone 13 from our list (model 3): 128GB, 4GB RAM, Midnight, Very good, 90% battery
    private static NewListing knownPhone(String price) {
        return new NewListing(3, null, null, 128, 4, "Midnight", 2, 90, new BigDecimal(price), null, false);
    }

    private static NewListing customPhone(String brand, String model) {
        return new NewListing(null, brand, model, 64, null, "Black", 2, 90, new BigDecimal("199.99"), null, false);
    }

    private static Map<String, Object> modelRow() {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("model_id", 3);
        r.put("brand", "Apple");
        r.put("model_name", "iPhone 13");
        r.put("image_url", "/images/phones/apple-iphone-13.jpg");
        r.put("colours", "Midnight, Starlight, Pink");
        r.put("ram_options", "4GB");
        r.put("storage_options", "128 / 256 / 512");
        return r;
    }

    // a database where model 3 and grade 2 exist; referencePrice is the 2024 Amazon UK price (or null)
    private static FakeDb databaseWith(String referencePrice) {
        return new FakeDb().respond(call -> {
            if (!call.method().equals("query")) return null;
            if (call.sql().contains("FROM phone_model")) return List.of(modelRow());
            if (call.sql().contains("FROM condition_grades")) return List.of(row("grade_id", 2));
            if (call.sql().contains("phone_reference_price")) {
                return referencePrice == null ? List.of() : List.of(priceRow(128, referencePrice, "Amazon UK"));
            }
            if (call.sql().contains("FROM phone_listing")) return List.of(row("listing_id", 11));
            return null;
        });
    }

    private static Map<String, Object> priceRow(int storageGb, String priceGbp, String source) {
        Map<String, Object> r = new LinkedHashMap<>();
        r.put("storage_gb", storageGb);
        r.put("price_gbp", new BigDecimal(priceGbp));
        r.put("source", source);
        return r;
    }

    // a database where model 3 and grade 2 exist and the phone has these reference prices
    private static FakeDb databaseWithPrices(List<Map<String, Object>> prices) {
        return new FakeDb().respond(call -> {
            if (!call.method().equals("query")) return null;
            if (call.sql().contains("FROM phone_model")) return List.of(modelRow());
            if (call.sql().contains("FROM condition_grades")) return List.of(row("grade_id", 2));
            if (call.sql().contains("phone_reference_price")) return prices;
            if (call.sql().contains("FROM phone_listing")) return List.of(row("listing_id", 11));
            return null;
        });
    }

    @Test
    void createRejectsABlankColour() {
        NewListing in = new NewListing(3, null, null, 128, 4, "  ", 2, 90, new BigDecimal("100"), null, false);
        assertThatThrownBy(() -> service.create(1, in))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("colour");
    }

    @Test
    void createRejectsAColourOver60Characters() {
        NewListing in = new NewListing(null, "Sony", "Xperia", 128, null, "x".repeat(61), 2, 90, new BigDecimal("100"), null, false);
        assertThatThrownBy(() -> service.create(1, in))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("colour");
    }

    @Test
    void createRejectsAMissingOrSillyStorageSize() {
        for (Integer storage : Arrays.asList(null, 0, 4096)) {
            NewListing in = new NewListing(3, null, null, storage, 4, "Midnight", 2, 90, new BigDecimal("100"), null, false);
            assertThatThrownBy(() -> service.create(1, in))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("storage");
        }
    }

    @Test
    void createRejectsRamOutsideOneTo64() {
        NewListing in = new NewListing(null, "Sony", "Xperia", 128, 65, "Black", 2, 90, new BigDecimal("100"), null, false);
        assertThatThrownBy(() -> service.create(1, in))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("RAM");
    }

    @Test
    void createRejectsBatteryHealthOutsideOneToHundred() {
        for (int battery : new int[] {0, 101}) {
            NewListing in = new NewListing(3, null, null, 128, 4, "Midnight", 2, battery, new BigDecimal("100"), null, false);
            assertThatThrownBy(() -> service.create(1, in))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Battery");
        }
    }

    @Test
    void createRejectsBadPrices() {
        for (String price : new String[] {"0", "-5", "100000000", "199.999"}) {
            assertThatThrownBy(() -> service.create(1, knownPhone(price)))
                    .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("price");
        }
    }

    @Test
    void createRejectsADescriptionOver2000Characters() {
        NewListing in = new NewListing(3, null, null, 128, 4, "Midnight", 2, 90, new BigDecimal("100"), "x".repeat(2001), false);
        assertThatThrownBy(() -> service.create(1, in))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("description");
    }

    @Test
    void aPhoneNotInOurListNeedsABrandAndModel() {
        assertThatThrownBy(() -> service.create(1, customPhone(" ", "")))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                        .containsOnlyKeys("customBrand", "customModel"));
        assertThatThrownBy(() -> service.create(1, customPhone("x".repeat(41), "Xperia")))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                        .containsOnlyKeys("customBrand"));
    }

    @Test
    void createReportsEveryBadFieldAtOnce() {
        NewListing in = new NewListing(null, "", "", null, 0, " ", null, 0, new BigDecimal("1.234"), null, false);
        assertThatThrownBy(() -> service.create(1, in))
                .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                        .containsOnlyKeys("customBrand", "customModel", "storageGb", "ramGb", "colour",
                                "gradeId", "battery", "price"));
    }

    // ---------- creating a listing: checks against the phone's own options ----------

    @Test
    void createRejectsAPhoneModelThatDoesNotExist() {
        FakeDb fake = new FakeDb();   // every query comes back empty

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, knownPhone("100")))
                    .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                            .containsKey("modelId"));
        }

        assertThat(fake.calls("createListing")).isEmpty();
    }

    @Test
    void createOnlyAllowsTheColoursThePhoneCameIn() {
        FakeDb fake = databaseWith(null);
        NewListing in = new NewListing(3, null, null, 128, 4, "Bright Orange", 2, 90, new BigDecimal("100"), null, false);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, in))
                    .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                            .containsOnlyKeys("colour"));
        }

        assertThat(fake.calls("createListing")).isEmpty();
    }

    @Test
    void theColourCheckIgnoresUpperAndLowerCase() {
        FakeDb fake = databaseWith(null);
        NewListing in = new NewListing(3, null, null, 128, 4, "midnight", 2, 90, new BigDecimal("100"), null, false);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, in);
        }

        assertThat(fake.calls("createListing")).hasSize(1);
    }

    @Test
    void createOnlyAllowsTheRamThePhoneCameWith() {
        FakeDb fake = databaseWith(null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            for (Integer ram : Arrays.asList(8, null)) {
                NewListing in = new NewListing(3, null, null, 128, ram, "Midnight", 2, 90, new BigDecimal("100"), null, false);
                assertThatThrownBy(() -> service.create(2, in))
                        .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                                .containsOnlyKeys("ramGb"));
            }
        }
    }

    @Test
    void createAllowsAStorageSizeThatIsNotInThePhonesList() {
        // the dataset can miss sizes, so "Other" sizes are allowed
        FakeDb fake = databaseWith(null);
        NewListing in = new NewListing(3, null, null, 64, 4, "Midnight", 2, 90, new BigDecimal("100"), null, false);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, in);
        }

        assertThat(fake.calls("createListing")).hasSize(1);
    }

    @Test
    void createRejectsAConditionThatDoesNotExist() {
        FakeDb fake = new FakeDb().respond(call ->
                call.method().equals("query") && call.sql().contains("FROM phone_model") ? List.of(modelRow()) : null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, knownPhone("100")))
                    .isInstanceOfSatisfying(ValidationException.class, e -> assertThat(e.fieldErrors())
                            .containsOnlyKeys("gradeId"));
        }

        assertThat(fake.calls("createListing")).isEmpty();
    }

    // ---------- creating a listing: the 90% price warning ----------

    @Test
    void aPriceOver90PercentOfTheAmazonUkPriceGetsAWarning() {
        FakeDb fake = databaseWith("400.00");   // 90% = 360.00

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, knownPhone("360.01")))
                    .isInstanceOf(PriceWarningException.class)
                    .hasMessageContaining("£400.00").hasMessageContaining("£360.00");
        }

        assertThat(fake.calls("createListing")).isEmpty();
    }

    @Test
    void aPriceAtExactly90PercentIsFine() {
        FakeDb fake = databaseWith("400.00");

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, knownPhone("360.00"));
        }

        assertThat(fake.calls("createListing")).hasSize(1);
    }

    @Test
    void tickingListItAnywaySkipsTheWarning() {
        FakeDb fake = databaseWith("400.00");
        NewListing in = new NewListing(3, null, null, 128, 4, "Midnight", 2, 90, new BigDecimal("399"), null, true);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, in);
        }

        assertThat(fake.calls("createListing")).hasSize(1);
    }

    @Test
    void noReferencePriceMeansNoWarning() {
        FakeDb fake = databaseWith(null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, knownPhone("9999"));
        }

        assertThat(fake.calls("createListing")).hasSize(1);
    }

    @Test
    void theWarningSaysWhenThePriceIsTheMedianOfSeveralShops() {
        FakeDb fake = databaseWithPrices(List.of(priceRow(128, "400.00", "median of 3 shops")));

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, knownPhone("399")))
                    .isInstanceOf(PriceWarningException.class)
                    .hasMessageContaining("the median of 3 shops")
                    .hasMessageNotContaining("GB model");
        }
    }

    @Test
    void anOtherStorageSizeUsesTheNearestListedSize() {
        // the phone only has 256GB and 512GB prices; the seller picked "Other" 64GB, so 256GB is used
        FakeDb fake = databaseWithPrices(List.of(
                priceRow(256, "400.00", "Amazon UK"),
                priceRow(512, "500.00", "Amazon UK")));
        NewListing in = new NewListing(3, null, null, 64, 4, "Midnight", 2, 90, new BigDecimal("361"), null, false);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThatThrownBy(() -> service.create(2, in))
                    .isInstanceOf(PriceWarningException.class)
                    .hasMessageContaining("£400.00 on Amazon UK, for the 256GB model");
        }
    }

    @Test
    void aSizeHalfwayBetweenTwoUsesTheSmallerOne() {
        FakeDb fake = databaseWithPrices(List.of(
                priceRow(128, "300.00", "Amazon DE"),
                priceRow(256, "400.00", "Amazon DE")));

        try (MockedStatic<DBManager> ignored = fake.install()) {
            ListingService.ReferencePrice reference = service.referencePrice(3, 192);
            assertThat(reference.storageGb()).isEqualTo(128);
            assertThat(reference.priceGbp()).isEqualByComparingTo("300.00");
            assertThat(reference.source()).isEqualTo("Amazon DE");
        }
    }

    @Test
    void anExactStorageSizeIsUsedWhenThereIsOne() {
        FakeDb fake = databaseWithPrices(List.of(
                priceRow(128, "300.00", "Amazon UK"),
                priceRow(256, "400.00", "Amazon UK")));

        try (MockedStatic<DBManager> ignored = fake.install()) {
            assertThat(service.referencePrice(3, 256).priceGbp()).isEqualByComparingTo("400.00");
        }
    }

    // ---------- creating a listing: saving ----------

    @Test
    void createSavesAPhoneFromOurListThenPublishesIt() {
        FakeDb fake = databaseWith(null);
        NewListing in = new NewListing(3, null, null, 128, 4, " Midnight ", 2, 90, new BigDecimal("199.99"), " Nice phone ", false);

        Integer id;
        try (MockedStatic<DBManager> ignored = fake.install()) {
            id = service.create(2, in);
        }

        assertThat(id).isEqualTo(11);
        assertThat(Arrays.asList(fake.calls("createListing").get(0).args()))
                .containsExactly(2, 3, null, null, 2, 199.99, "Midnight", 128, 4, 90);
        assertThat(Arrays.asList(fake.calls("updateListingNotes").get(0).args()))
                .containsExactly(11, "Nice phone");
        assertThat(Arrays.asList(fake.calls("updateListingStatus").get(0).args()))
                .containsExactly(11, "active");
    }

    @Test
    void createSavesAPhoneNotInOurListWithItsTypedInName() {
        FakeDb fake = databaseWith("1.00");   // a reference price is never looked at for these

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, customPhone(" Sony ", " Xperia 5 V "));
        }

        assertThat(Arrays.asList(fake.calls("createListing").get(0).args()))
                .containsExactly(2, null, "Sony", "Xperia 5 V", 2, 199.99, "Black", 64, null, 90);
        assertThat(fake.calls("query")).noneMatch(c -> c.sql().contains("phone_reference_price"));
    }

    @Test
    void createSkipsTheNotesWhenThereAreNone() {
        FakeDb fake = databaseWith(null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, knownPhone("199.99"));
        }

        assertThat(fake.calls("updateListingNotes")).isEmpty();
        assertThat(fake.calls("updateListingStatus")).hasSize(1);
    }

    // ---------- creating a listing: "What's included" (sustainability score) ----------

    @Test
    void createSavesTheWhatsIncludedAnswers() {
        FakeDb fake = databaseWith(null);
        NewListing in = new NewListing(3, null, null, 128, 4, "Midnight", 2, 90, new BigDecimal("199.99"), null,
                false, true, false);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, in);
        }

        assertThat(Arrays.asList(fake.calls("updateListingEcoAnswers").get(0).args()))
                .containsExactly(11, true, false);
        // saved before the listing goes live, like the notes
        assertThat(fake.calls("updateListingStatus")).hasSize(1);
    }

    @Test
    void createSkipsTheWhatsIncludedAnswersWhenNoneAreTicked() {
        FakeDb fake = databaseWith(null);

        try (MockedStatic<DBManager> ignored = fake.install()) {
            service.create(2, knownPhone("199.99"));
        }

        assertThat(fake.calls("updateListingEcoAnswers")).isEmpty();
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
