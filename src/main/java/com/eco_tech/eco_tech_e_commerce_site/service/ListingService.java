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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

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

    // limits that match the phone_listing columns and the sell form
    private static final Set<Integer> STORAGE_SIZES = Set.of(64, 128, 256, 512, 1024);
    private static final int MAX_COLOUR = 30;                                    // colour varchar(30)
    private static final int MAX_NOTES = 2000;                                   // same as the form's maxlength
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");   // price decimal(10,2)

    // ---------- reading ----------

    public List<Listing> search(String keyword, String brand, BigDecimal maxPrice, String sort) {
        return search(keyword, brand, maxPrice, sort, ListingFilters.none());
    }

    // the browse page's search box, brand, max price and sort, plus the "Refine results" filters.
    // every value goes in as a ? parameter, never pasted into the sql
    public List<Listing> search(String keyword, String brand, BigDecimal maxPrice, String sort,
                                ListingFilters filters) {
        ListingFilters f = filters == null ? ListingFilters.none() : filters;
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
        if (!f.gradeIds().isEmpty()) {
            // one ? per ticked condition
            sql.append(" AND pl.grade_id IN (")
               .append(String.join(", ", Collections.nCopies(f.gradeIds().size(), "?")))
               .append(")");
            params.addAll(f.gradeIds());
        }
        if (f.minEco() != null) {
            // listings with no score row have no total_pts, so they drop out here
            sql.append(" AND ls.total_pts >= ?");
            params.add(f.minEco());
        }
        if (f.minBattery() != null) {
            sql.append(" AND pl.battery_health_pct >= ?");
            params.add(f.minBattery());
        }
        if (f.storageGb() != null) {
            sql.append(" AND pl.storage_gb = ?");
            params.add(f.storageGb());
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

        // collect every problem at once (keyed by the form field's name) so the page can show them all
        Map<String, String> errors = new LinkedHashMap<>();
        if (modelId == null) errors.put("modelId", "Choose your phone from the list.");
        if (storageGb == null || !STORAGE_SIZES.contains(storageGb)) errors.put("storageGb", "Choose a storage size.");
        if (!hasText(colour)) {
            errors.put("colour", "Enter a colour.");
        } else if (colour.trim().length() > MAX_COLOUR) {
            errors.put("colour", "The colour can be " + MAX_COLOUR + " characters at most.");
        }
        if (gradeId == null) errors.put("gradeId", "Choose the phone's condition.");
        if (battery == null || battery < 1 || battery > 100) {
            errors.put("battery", "Battery health should be between 1 and 100.");
        }
        if (price == null || price.signum() <= 0) {
            errors.put("price", "Enter a price above 0.");
        } else if (price.compareTo(MAX_PRICE) > 0) {
            errors.put("price", "That price is too high.");
        } else if (price.stripTrailingZeros().scale() > 2) {
            errors.put("price", "The price can only go down to pence (2 decimal places).");
        }
        if (notes != null && notes.trim().length() > MAX_NOTES) {
            errors.put("notes", "The description can be " + MAX_NOTES + " characters at most.");
        }
        if (!errors.isEmpty()) throw new ValidationException(errors);

        // only ask the database once everything else is fine
        if (Sql.run(() -> DBManager.query(
                "SELECT model_id FROM phone_model WHERE model_id = ?", modelId)).isEmpty()) {
            errors.put("modelId", "Choose your phone from the list.");
        }
        if (Sql.run(() -> DBManager.query(
                "SELECT grade_id FROM condition_grades WHERE grade_id = ?", gradeId)).isEmpty()) {
            errors.put("gradeId", "Choose the phone's condition.");
        }
        if (!errors.isEmpty()) throw new ValidationException(errors);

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
