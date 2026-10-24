package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import com.eco_tech.eco_tech_e_commerce_site.model.ConditionGrade;
import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.ListingScore;
import com.eco_tech.eco_tech_e_commerce_site.model.PhoneModel;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Listing logic. All database access goes through DBManager, which returns rows as maps;
 * this class turns those rows into Listing objects (the model package).
 */
@Service
public class ListingService {

    /** One query shape shared by browse and the detail page. */
    private static final String LISTING_SELECT = """
            SELECT pl.listing_id, pl.seller_id, pl.price, pl.colour, pl.storage_gb,
                   pl.battery_health_pct, pl.notes, pl.status,
                   pm.model_id, pm.brand, pm.model_name,
                   cg.grade_id, cg.name AS grade_name, cg.points AS grade_points,
                   ls.total_pts, ls.distance_km
            FROM phone_listing pl
            JOIN phone_model pm ON pm.model_id = pl.model_id
            JOIN condition_grades cg ON cg.grade_id = pl.grade_id
            LEFT JOIN listing_scores ls ON ls.listing_id = pl.listing_id
            """;

    /** A database call that is allowed to throw SQLException. */
    private interface SqlCall<T> {
        T run() throws SQLException;
    }

    // ------------------------------------------------------------
    // Browse page
    // ------------------------------------------------------------

    /** Active listings, with optional keyword, brand and max price. Null or blank means "no filter". */
    public List<Listing> search(String keyword, String brand, BigDecimal maxPrice) {
        StringBuilder sql = new StringBuilder(LISTING_SELECT).append(" WHERE pl.status = 'active'");
        List<Object> params = new ArrayList<>();

        if (hasText(keyword)) {
            sql.append(" AND (LOWER(pm.model_name) LIKE ? OR LOWER(pm.brand) LIKE ?)");
            String like = "%" + keyword.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        if (hasText(brand)) {
            sql.append(" AND pm.brand = ?");
            params.add(brand.trim());
        }
        if (maxPrice != null) {
            sql.append(" AND pl.price <= ?");
            params.add(maxPrice);
        }
        sql.append(" ORDER BY pl.listing_id DESC");

        List<Map<String, Object>> rows = call(() -> DBManager.query(sql.toString(), params.toArray()));
        List<Listing> listings = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            listings.add(toListing(row));
        }
        return listings;
    }

    // ------------------------------------------------------------
    // Detail page
    // ------------------------------------------------------------

    public Listing getById(Integer id) {
        List<Map<String, Object>> rows =
                call(() -> DBManager.query(LISTING_SELECT + " WHERE pl.listing_id = ?", id));
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("No listing with id " + id);
        }
        return toListing(rows.get(0));
    }

    // ------------------------------------------------------------
    // Sell form
    // ------------------------------------------------------------

    /**
     * Turns the sell form's text into database ids and saves the listing.
     * TEMPORARY: the seller is looked up by display name, falling back to the first user,
     * until login exists.
     */
    public Integer create(String brand, String model, String storage, String colour,
                          String condition, Integer battery, BigDecimal price, String username) {

        if (!hasText(colour))  throw new IllegalArgumentException("Enter a colour.");
        if (battery == null)   throw new IllegalArgumentException("Enter the battery health.");
        if (price == null)     throw new IllegalArgumentException("Enter a price.");

        String digits = storage == null ? "" : storage.replaceAll("\\D", "");
        if (digits.isEmpty())  throw new IllegalArgumentException("Choose a storage size.");
        int storageGb = Integer.parseInt(digits);

        int sellerId = findSellerId(username);

        // "Very good · Light wear" -> "Very good"
        String gradeName = condition == null ? "" : condition.split("·")[0].trim();

        List<Map<String, Object>> models = call(() -> DBManager.query(
                "SELECT model_id FROM phone_model WHERE brand = ? AND LOWER(model_name) = LOWER(?)",
                brand, model == null ? "" : model.trim()));
        if (models.isEmpty()) {
            throw new IllegalArgumentException("That phone model is not in the database yet.");
        }
        int modelId = ((Number) models.get(0).get("model_id")).intValue();

        List<Map<String, Object>> grades = call(() -> DBManager.query(
                "SELECT grade_id FROM condition_grades WHERE LOWER(name) = LOWER(?)", gradeName));
        if (grades.isEmpty()) {
            throw new IllegalArgumentException("Unknown condition: " + gradeName);
        }
        int gradeId = ((Number) grades.get(0).get("grade_id")).intValue();

        call(() -> DBManager.createListing(
                sellerId, modelId, gradeId, price.doubleValue(), colour.trim(), storageGb, battery));

        // createListing returns only a row count, so look up the id of the row just added.
        List<Map<String, Object>> latest = call(() -> DBManager.query(
                "SELECT listing_id FROM phone_listing WHERE seller_id = ? ORDER BY listing_id DESC LIMIT 1",
                sellerId));
        int listingId = ((Number) latest.get(0).get("listing_id")).intValue();

        call(() -> DBManager.updateListingStatus(listingId, "active"));
        return listingId;
    }

    // ------------------------------------------------------------
    // Bidding: not possible until the database has a bids table
    // ------------------------------------------------------------

    public void placeBid(Integer listingId, BigDecimal amount, String username) {
        throw new UnsupportedOperationException("Bidding needs a bids table in the database first.");
    }

    // ------------------------------------------------------------
    // Row -> object
    // ------------------------------------------------------------

    private Listing toListing(Map<String, Object> row) {
        Listing listing = new Listing();
        listing.setId(toInt(row.get("listing_id")));
        listing.setPrice(toBigDecimal(row.get("price")));
        listing.setColour((String) row.get("colour"));
        listing.setStorageGb(toInt(row.get("storage_gb")));
        listing.setBatteryHealthPct(toInt(row.get("battery_health_pct")));
        listing.setNotes((String) row.get("notes"));
        if (row.get("status") != null) {
            listing.setStatus(Listing.Status.valueOf(row.get("status").toString()));
        }

        User seller = new User();
        seller.setId(toInt(row.get("seller_id")));
        listing.setSeller(seller);

        PhoneModel model = new PhoneModel();
        model.setId(toInt(row.get("model_id")));
        model.setBrand((String) row.get("brand"));
        model.setModelName((String) row.get("model_name"));
        listing.setModel(model);

        ConditionGrade grade = new ConditionGrade();
        grade.setId(toInt(row.get("grade_id")));
        grade.setName((String) row.get("grade_name"));
        grade.setPoints(toBigDecimal(row.get("grade_points")));
        listing.setGrade(grade);

        if (row.get("total_pts") != null) {            // the LEFT JOIN gives null if no score row exists
            ListingScore score = new ListingScore();
            score.setListingId(listing.getId());
            score.setTotalPts(toInt(row.get("total_pts")));
            score.setDistanceKm(toInt(row.get("distance_km")));
            listing.setScore(score);
        }
        return listing;
    }

    private Integer toInt(Object value) {
        return value == null ? null : ((Number) value).intValue();
    }

    private BigDecimal toBigDecimal(Object value) {
        if (value == null) return null;
        return value instanceof BigDecimal ? (BigDecimal) value : new BigDecimal(value.toString());
    }

    // ------------------------------------------------------------
    // helpers
    // ------------------------------------------------------------

    private int findSellerId(String username) {
        List<Map<String, Object>> users = call(() -> DBManager.query(
                "SELECT user_id FROM users WHERE display_name = ?", username));
        if (users.isEmpty()) {
            users = call(() -> DBManager.query("SELECT user_id FROM users ORDER BY user_id LIMIT 1"));
        }
        if (users.isEmpty()) {
            throw new IllegalStateException("There are no users in the database to own the listing.");
        }
        return ((Number) users.get(0).get("user_id")).intValue();
    }

    /** Runs a database call and turns the checked SQLException into an unchecked one. */
    private <T> T call(SqlCall<T> sqlCall) {
        try {
            return sqlCall.run();
        } catch (SQLException e) {
            throw new IllegalStateException("Database error: " + e.getMessage(), e);
        }
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
