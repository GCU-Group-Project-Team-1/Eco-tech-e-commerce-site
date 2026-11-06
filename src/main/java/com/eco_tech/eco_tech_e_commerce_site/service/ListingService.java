package com.eco_tech.eco_tech_e_commerce_site.service;

import com.eco_tech.eco_tech_e_commerce_site.database.DBManager;
import com.eco_tech.eco_tech_e_commerce_site.model.ConditionGrade;
import com.eco_tech.eco_tech_e_commerce_site.model.Listing;
import com.eco_tech.eco_tech_e_commerce_site.model.ListingScore;
import com.eco_tech.eco_tech_e_commerce_site.model.PhoneModel;
import com.eco_tech.eco_tech_e_commerce_site.model.User;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ListingService {

    // same select for browse, the detail page and the account page
    private static final String LISTING_SELECT = """
            SELECT pl.listing_id, pl.seller_id, pl.price, pl.colour, pl.storage_gb,
                   pl.battery_health_pct, pl.notes, pl.status, pl.created_at,
                   pm.model_id, pm.brand, pm.model_name, pm.image_url,
                   cg.grade_id, cg.name AS grade_name, cg.points AS grade_points,
                   ls.total_pts, ls.battery_pts, ls.condition_pts, ls.packaging_pts, ls.charger_pts
            FROM phone_listing pl
            JOIN phone_model pm ON pm.model_id = pl.model_id
            JOIN condition_grades cg ON cg.grade_id = pl.grade_id
            LEFT JOIN listing_scores ls ON ls.listing_id = pl.listing_id
            """;

    // the only ORDER BY text that ever reaches the sql comes from this list
    // (never paste what the browser sends straight into a query)
    private static final String DEFAULT_SORT = "pl.listing_id DESC";
    private static final Map<String, String> SORTS = Map.of(
            "price-low", "pl.price ASC, pl.listing_id DESC",
            "price-high", "pl.price DESC, pl.listing_id DESC",
            "eco", "ls.total_pts DESC, pl.listing_id DESC");

    // ---------- reading ----------

    public List<Listing> search(String keyword, String brand, BigDecimal maxPrice, String sort) {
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
        sql.append(" ORDER BY ").append(orderBy(sort));

        return toListings(Sql.run(() -> DBManager.query(sql.toString(), params.toArray())));
    }

    public List<Listing> findBySeller(Integer sellerId) {
        return toListings(Sql.run(() -> DBManager.query(
                LISTING_SELECT + " WHERE pl.seller_id = ? AND pl.status <> 'withdrawn' ORDER BY pl.listing_id DESC",
                sellerId)));
    }

    public Listing getById(Integer id) {
        List<Map<String, Object>> rows = Sql.run(() -> DBManager.query(
                LISTING_SELECT + " WHERE pl.listing_id = ?", id));
        if (rows.isEmpty()) {
            throw new IllegalArgumentException("No listing with id " + id);
        }
        Listing listing = toListing(rows.get(0));
        loadDetails(listing);
        return listing;
    }

    // for the dropdowns on the sell form
    public List<PhoneModel> allModels() {
        List<PhoneModel> models = new ArrayList<>();
        for (Map<String, Object> row : Sql.run(() -> DBManager.query(
                "SELECT model_id, brand, model_name FROM phone_model ORDER BY brand, model_name"))) {
            PhoneModel model = new PhoneModel();
            model.setId(Sql.toInt(row.get("model_id")));
            model.setBrand((String) row.get("brand"));
            model.setModelName((String) row.get("model_name"));
            models.add(model);
        }
        return models;
    }

    public List<ConditionGrade> allGrades() {
        List<ConditionGrade> grades = new ArrayList<>();
        for (Map<String, Object> row : Sql.run(() -> DBManager.query(
                "SELECT grade_id, name, points FROM condition_grades ORDER BY points DESC"))) {
            ConditionGrade grade = new ConditionGrade();
            grade.setId(Sql.toInt(row.get("grade_id")));
            grade.setName((String) row.get("name"));
            grade.setPoints(Sql.toDecimal(row.get("points")));
            grades.add(grade);
        }
        return grades;
    }

    // ---------- writing ----------

    public Integer create(Integer sellerId, Integer modelId, Integer gradeId, Integer storageGb,
                          String colour, Integer battery, BigDecimal price, String notes) {

        if (!hasText(colour)) throw new IllegalArgumentException("Enter a colour.");
        if (storageGb == null || storageGb <= 0) throw new IllegalArgumentException("Choose a storage size.");
        if (battery == null || battery < 1 || battery > 100) {
            throw new IllegalArgumentException("Battery health should be between 1 and 100.");
        }
        if (price == null || price.signum() <= 0) throw new IllegalArgumentException("Enter a price above 0.");

        Sql.run(() -> DBManager.createListing(
                sellerId, modelId, gradeId, price.doubleValue(), colour.trim(), storageGb, battery));

        // createListing only gives back a row count, so grab the id of the newest one
        List<Map<String, Object>> latest = Sql.run(() -> DBManager.query(
                "SELECT listing_id FROM phone_listing WHERE seller_id = ? ORDER BY listing_id DESC LIMIT 1",
                sellerId));
        int listingId = Sql.toInt(latest.get(0).get("listing_id"));

        if (hasText(notes)) {
            Sql.run(() -> DBManager.updateListingNotes(listingId, notes.trim()));
        }
        Sql.run(() -> DBManager.updateListingStatus(listingId, "active"));
        return listingId;
    }

    // sellers can only pull their own listings, and only ones that aren't sold
    public boolean withdraw(Integer listingId, Integer sellerId) {
        int rows = Sql.run(() -> DBManager.executeUpdate(
                "UPDATE phone_listing SET status = 'withdrawn' "
                        + "WHERE listing_id = ? AND seller_id = ? AND status IN ('draft', 'active')",
                listingId, sellerId));
        return rows == 1;
    }

    // there's no orders table so buying just marks the phone as sold
    // the where clause stops two people buying the same phone, or you buying your own
    public boolean buy(Integer listingId, Integer buyerId) {
        int rows = Sql.run(() -> DBManager.executeUpdate(
                "UPDATE phone_listing SET status = 'sold' "
                        + "WHERE listing_id = ? AND status = 'active' AND seller_id <> ?",
                listingId, buyerId));
        return rows == 1;
    }

    // ---------- turning rows into objects ----------

    private List<Listing> toListings(List<Map<String, Object>> rows) {
        List<Listing> listings = new ArrayList<>();
        for (Map<String, Object> row : rows) {
            listings.add(toListing(row));
        }
        return listings;
    }

    private Listing toListing(Map<String, Object> row) {
        Listing listing = new Listing();
        listing.setId(Sql.toInt(row.get("listing_id")));
        listing.setPrice(Sql.toDecimal(row.get("price")));
        listing.setColour((String) row.get("colour"));
        listing.setStorageGb(Sql.toInt(row.get("storage_gb")));
        listing.setBatteryHealthPct(Sql.toInt(row.get("battery_health_pct")));
        listing.setNotes((String) row.get("notes"));
        listing.setCreatedAt(Sql.toDateTime(row.get("created_at")));
        if (row.get("status") != null) {
            listing.setStatus(Listing.Status.valueOf(row.get("status").toString()));
        }

        User seller = new User();
        seller.setId(Sql.toInt(row.get("seller_id")));
        listing.setSeller(seller);

        PhoneModel model = new PhoneModel();
        model.setId(Sql.toInt(row.get("model_id")));
        model.setBrand((String) row.get("brand"));
        model.setModelName((String) row.get("model_name"));
	model.setImageUrl((String) row.get("image_url"));
        listing.setModel(model);

        ConditionGrade grade = new ConditionGrade();
        grade.setId(Sql.toInt(row.get("grade_id")));
        grade.setName((String) row.get("grade_name"));
        grade.setPoints(Sql.toDecimal(row.get("grade_points")));
        listing.setGrade(grade);

        // left join, so this is null if the listing has no score row
        if (row.get("total_pts") != null) {
            ListingScore score = new ListingScore();
            score.setListingId(listing.getId());
            score.setTotalPts(Sql.toInt(row.get("total_pts")));
            score.setBatteryPts(Sql.toInt(row.get("battery_pts")));
            score.setConditionPts(Sql.toDecimal(row.get("condition_pts")));
            score.setPackagingPts(Sql.toInt(row.get("packaging_pts")));
            score.setChargerPts(Sql.toInt(row.get("charger_pts")));
            listing.setScore(score);
        }
        return listing;
    }

    // extra stuff only the detail page needs: seller name and the phone's specs
    private void loadDetails(Listing listing) {
        int modelId = listing.getModel().getId();
        int sellerId = listing.getSeller().getId();

        List<Map<String, Object>> sellers = Sql.run(() -> DBManager.query(
                "SELECT display_name FROM users WHERE user_id = ?", sellerId));
        if (!sellers.isEmpty()) {
            listing.getSeller().setDisplayName((String) sellers.get(0).get("display_name"));
        }

        List<Map<String, Object>> specs = Sql.run(() -> DBManager.query("""
                SELECT os, display_size_in, display_type, chipset, ram_options,
                       battery_mah, weight_g, repairability_index, energy_class, nfc
                FROM phone_model
                WHERE model_id = ?
                """, modelId));
        if (!specs.isEmpty()) {
            Map<String, Object> row = specs.get(0);
            PhoneModel model = listing.getModel();
            model.setOs((String) row.get("os"));
            model.setDisplaySizeIn(Sql.toDecimal(row.get("display_size_in")));
            model.setDisplayType((String) row.get("display_type"));
            model.setChipset((String) row.get("chipset"));
            model.setRamOptions((String) row.get("ram_options"));
            model.setBatteryMah(Sql.toInt(row.get("battery_mah")));
            model.setWeightG(Sql.toDecimal(row.get("weight_g")));
            model.setRepairabilityIndex(Sql.toDecimal(row.get("repairability_index")));
            model.setEnergyClass(row.get("energy_class") == null ? null : row.get("energy_class").toString());
            model.setNfc(Sql.toBool(row.get("nfc")));
        }
    }

    // missing or unknown sort = newest first
    private String orderBy(String sort) {
        if (sort == null) return DEFAULT_SORT;
        return SORTS.getOrDefault(sort.trim(), DEFAULT_SORT);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
