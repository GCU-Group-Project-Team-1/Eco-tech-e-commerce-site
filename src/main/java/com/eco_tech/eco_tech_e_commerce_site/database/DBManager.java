package com.eco_tech.eco_tech_e_commerce_site.database;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class DBManager {

    // Override these with environment variables if your MariaDB setup differs.
    private static final String URL = System.getenv().getOrDefault(
            "ECOTECH_DB_URL", "jdbc:mariadb://localhost:3306/phone_data");
    private static final String USER = System.getenv().getOrDefault(
            "ECOTECH_DB_USER", "root");
    private static final String PASSWORD = System.getenv().getOrDefault(
            "ECOTECH_DB_PASSWORD", "");

    private DBManager() {
    }

    // --------------------------------------------------
    // CONNECTION
    // --------------------------------------------------

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // --------------------------------------------------
    // DATABASE DISCOVERY
    // --------------------------------------------------

    public static List<String> getDatabaseObjects() throws SQLException {
        List<String> names = new ArrayList<>();

        try (Connection connection = getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            try (ResultSet result = metadata.getTables(
                    connection.getCatalog(),
                    null,
                    "%",
                    new String[]{"TABLE", "VIEW"})) {

                while (result.next()) {
                    names.add(result.getString("TABLE_NAME"));
                }
            }
        }

        return names;
    }

    // --------------------------------------------------
    // GENERIC READ OPERATIONS
    // --------------------------------------------------

    public static List<Map<String, Object>> getAll(String objectName)
            throws SQLException {

        String object = requireDatabaseObject(objectName);
        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery(
                     "SELECT * FROM " + quoteIdentifier(object))) {

            ResultSetMetaData metadata = result.getMetaData();
            int columnCount = metadata.getColumnCount();

            while (result.next()) {
                Map<String, Object> row = new LinkedHashMap<>();

                for (int i = 1; i <= columnCount; i++) {
                    row.put(
                            metadata.getColumnLabel(i),
                            result.getObject(i)
                    );
                }

                rows.add(row);
            }
        }

        return rows;
    }

    public static Map<String, List<Map<String, Object>>>
            getAllDatabaseData() throws SQLException {

        Map<String, List<Map<String, Object>>> data =
                new LinkedHashMap<>();

        for (String object : getDatabaseObjects()) {
            data.put(object, getAll(object));
        }

        return data;
    }

    public static List<Map<String, Object>> query(
            String sql, Object... parameters) throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }

            try (ResultSet result = statement.executeQuery()) {
                ResultSetMetaData metadata = result.getMetaData();
                int columnCount = metadata.getColumnCount();

                while (result.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    for (int i = 1; i <= columnCount; i++) {
                        row.put(
                                metadata.getColumnLabel(i),
                                result.getObject(i)
                        );
                    }

                    rows.add(row);
                }
            }
        }

        return rows;
    }

    // --------------------------------------------------
    // GENERIC INSERT
    // --------------------------------------------------

    public static int insert(
            String tableName,
            Map<String, Object> values) throws SQLException {

        String table = requireTable(tableName);

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one column value is required.");
        }

        Set<String> columns = getColumns(table);

        for (String column : values.keySet()) {
            if (!columns.contains(column)) {
                throw new IllegalArgumentException(
                        "Unknown column '" + column + "' in " + table);
            }
        }

        StringBuilder sql = new StringBuilder("INSERT INTO ")
                .append(quoteIdentifier(table))
                .append(" (");

        StringBuilder placeholders = new StringBuilder();
        int index = 0;

        for (String column : values.keySet()) {
            if (index++ > 0) {
                sql.append(", ");
                placeholders.append(", ");
            }

            sql.append(quoteIdentifier(column));
            placeholders.append("?");
        }

        sql.append(") VALUES (")
                .append(placeholders)
                .append(")");

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            int parameter = 1;

            for (Object value : values.values()) {
                statement.setObject(parameter++, value);
            }

            return statement.executeUpdate();
        }
    }

    // --------------------------------------------------
    // GENERIC UPDATE
    // --------------------------------------------------

    public static int update(
            String tableName,
            String primaryKeyColumn,
            Object primaryKeyValue,
            Map<String, Object> values) throws SQLException {

        String table = requireTable(tableName);

        // Ensure the supplied column is the actual primary key.
        requirePrimaryKey(table, primaryKeyColumn);

        if (values == null || values.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one column value is required.");
        }

        Set<String> columns = getColumns(table);

        for (String column : values.keySet()) {
            if (!columns.contains(column)) {
                throw new IllegalArgumentException(
                        "Unknown column '" + column + "' in " + table);
            }

            if (column.equals(primaryKeyColumn)) {
                throw new IllegalArgumentException(
                        "The primary key cannot be changed by this method.");
            }
        }

        StringBuilder sql = new StringBuilder("UPDATE ")
                .append(quoteIdentifier(table))
                .append(" SET ");

        int index = 0;

        for (String column : values.keySet()) {
            if (index++ > 0) {
                sql.append(", ");
            }

            sql.append(quoteIdentifier(column)).append(" = ?");
        }

        sql.append(" WHERE ")
                .append(quoteIdentifier(primaryKeyColumn))
                .append(" = ?");

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql.toString())) {

            int parameter = 1;

            for (Object value : values.values()) {
                statement.setObject(parameter++, value);
            }

            statement.setObject(parameter, primaryKeyValue);

            return statement.executeUpdate();
        }
    }

    // --------------------------------------------------
    // GENERIC DELETE
    // --------------------------------------------------

    public static int delete(
            String tableName,
            String primaryKeyColumn,
            Object primaryKeyValue) throws SQLException {

        String table = requireTable(tableName);

        // Prevent accidental deletion using a non-primary-key column.
        requirePrimaryKey(table, primaryKeyColumn);

        String sql = "DELETE FROM " + quoteIdentifier(table)
                + " WHERE " + quoteIdentifier(primaryKeyColumn) + " = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, primaryKeyValue);

            return statement.executeUpdate();
        }
    }

    // --------------------------------------------------
    // GENERIC UPDATE/DELETE SQL
    // --------------------------------------------------

    public static int executeUpdate(
            String sql, Object... parameters) throws SQLException {

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }

            return statement.executeUpdate();
        }
    }

    // --------------------------------------------------
    // DATABASE VALIDATION HELPERS
    // --------------------------------------------------

    private static String requireDatabaseObject(String name)
            throws SQLException {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Database object name is required.");
        }

        for (String object : getDatabaseObjects()) {
            if (object.equals(name)) {
                return object;
            }
        }

        throw new IllegalArgumentException(
                "Unknown table or view in phone_data: " + name);
    }

    private static String requireTable(String name)
            throws SQLException {

        String object = requireDatabaseObject(name);

        try (Connection connection = getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            try (ResultSet result = metadata.getTables(
                    connection.getCatalog(),
                    null,
                    object,
                    new String[]{"TABLE"})) {

                if (result.next()) {
                    return object;
                }
            }
        }

        throw new IllegalArgumentException(
                "'" + object + "' is not a writable base table.");
    }

    private static Set<String> getColumns(String tableName)
            throws SQLException {

        Set<String> columns = new HashSet<>();

        try (Connection connection = getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            try (ResultSet result = metadata.getColumns(
                    connection.getCatalog(),
                    null,
                    tableName,
                    "%")) {

                while (result.next()) {
                    columns.add(result.getString("COLUMN_NAME"));
                }
            }
        }

        return columns;
    }

    /**
     * Confirms the column is the table's actual single-column primary key.
     * Composite primary keys are not supported by these generic methods.
     */
    private static void requirePrimaryKey(
            String tableName, String columnName) throws SQLException {

        String actualPrimaryKey = null;
        int primaryKeyCount = 0;

        try (Connection connection = getConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            try (ResultSet result = metadata.getPrimaryKeys(
                    connection.getCatalog(),
                    null,
                    tableName)) {

                while (result.next()) {
                    primaryKeyCount++;
                    actualPrimaryKey = result.getString("COLUMN_NAME");
                }
            }
        }

        if (primaryKeyCount != 1
                || !columnName.equals(actualPrimaryKey)) {
            throw new IllegalArgumentException(
                    "'" + columnName + "' is not the single-column "
                    + "primary key of " + tableName + ".");
        }
    }

    private static String quoteIdentifier(String identifier) {
        return "`" + identifier.replace("`", "``") + "`";
    }

    // --------------------------------------------------
    // USER METHODS
    // Password hashes are deliberately excluded from read results.
    // --------------------------------------------------

    public static List<Map<String, Object>> getAllUsers()
            throws SQLException {

        return query("""
                SELECT user_id, email, display_name, account_type,
                       is_admin, joined_at
                FROM users
                """);
    }

    public static List<Map<String, Object>> getUserById(int userId)
            throws SQLException {

        return query("""
                SELECT user_id, email, display_name, account_type,
                       is_admin, joined_at
                FROM users
                WHERE user_id = ?
                """, userId);
    }

    public static List<Map<String, Object>> getUserByEmail(String email)
            throws SQLException {

        return query("""
                SELECT user_id, email, display_name, account_type,
                       is_admin, joined_at
                FROM users
                WHERE email = ?
                """, email);
    }

    public static int createUser(
            String email,
            String displayName,
            String passwordHash,
            String accountType) throws SQLException {

        Map<String, Object> values = new LinkedHashMap<>();
        values.put("email", email);
        values.put("display_name", displayName);
        values.put("password_hash", passwordHash);
        values.put("account_type", accountType);

        return insert("users", values);
    }

    public static int updateUser(
            int userId,
            String email,
            String displayName,
            String accountType) throws SQLException {

        Map<String, Object> values = new LinkedHashMap<>();
        values.put("email", email);
        values.put("display_name", displayName);
        values.put("account_type", accountType);

        return update("users", "user_id", userId, values);
    }

    public static int deleteUser(int userId) throws SQLException {
        return delete("users", "user_id", userId);
    }

    // --------------------------------------------------
    // PHONE MODEL METHODS
    // --------------------------------------------------

    public static List<Map<String, Object>> getAllPhoneModels()
            throws SQLException {

        return getAll("phone_model");
    }

    public static List<Map<String, Object>> getPhoneModelById(int modelId)
            throws SQLException {

        return query(
                "SELECT * FROM phone_model WHERE model_id = ?",
                modelId);
    }

    // --------------------------------------------------
    // LISTING METHODS
    // --------------------------------------------------

    public static List<Map<String, Object>> getActiveListings()
            throws SQLException {

        return query("""
                SELECT pl.*, pm.brand, pm.model_name,
                       cg.name AS grade_name
                FROM phone_listing pl
                JOIN phone_model pm ON pl.model_id = pm.model_id
                JOIN condition_grades cg ON pl.grade_id = cg.grade_id
                WHERE pl.status = 'active'
                ORDER BY pl.created_at DESC
                """);
    }

    public static List<Map<String, Object>> getAllListings()
            throws SQLException {

        return query("""
                SELECT pl.*, pm.brand, pm.model_name,
                       cg.name AS grade_name
                FROM phone_listing pl
                JOIN phone_model pm ON pl.model_id = pm.model_id
                JOIN condition_grades cg ON pl.grade_id = cg.grade_id
                ORDER BY pl.created_at DESC
                """);
    }

    public static List<Map<String, Object>> getListingById(int listingId)
            throws SQLException {

        return query("""
                SELECT pl.*, pm.brand, pm.model_name,
                       cg.name AS grade_name
                FROM phone_listing pl
                JOIN phone_model pm ON pl.model_id = pm.model_id
                JOIN condition_grades cg ON pl.grade_id = cg.grade_id
                WHERE pl.listing_id = ?
                """, listingId);
    }

    public static List<Map<String, Object>> getListingsBySeller(
            int sellerId) throws SQLException {

        return query("""
                SELECT *
                FROM phone_listing
                WHERE seller_id = ?
                ORDER BY created_at DESC
                """, sellerId);
    }

    public static int createListing(
            int sellerId,
            int modelId,
            int gradeId,
            double price,
            String colour,
            int storageGb,
            int batteryHealthPct) throws SQLException {

        return createListing(sellerId, modelId, null, null, gradeId, price, colour, storageGb, null, batteryHealthPct);
    }

    // modelId is null for a phone that isn't in phone_model: customBrand and customModel are used instead.
    // ramGb can be null. Needs db/migration/V2__sell_flow.sql.
    public static int createListing(
            int sellerId,
            Integer modelId,
            String customBrand,
            String customModel,
            int gradeId,
            double price,
            String colour,
            int storageGb,
            Integer ramGb,
            int batteryHealthPct) throws SQLException {

        Map<String, Object> values = new LinkedHashMap<>();
        values.put("seller_id", sellerId);
        values.put("model_id", modelId);
        if (customBrand != null) values.put("custom_brand", customBrand);
        if (customModel != null) values.put("custom_model", customModel);
        values.put("grade_id", gradeId);
        values.put("price", price);
        values.put("colour", colour);
        values.put("storage_gb", storageGb);
        if (ramGb != null) values.put("ram_gb", ramGb);
        values.put("battery_health_pct", batteryHealthPct);

        return insert("phone_listing", values);
    }

    public static int updateListingPrice(
            int listingId, double price) throws SQLException {

        return update(
                "phone_listing",
                "listing_id",
                listingId,
                Map.of("price", price));
    }

    public static int updateListingStatus(
            int listingId, String status) throws SQLException {

        return update(
                "phone_listing",
                "listing_id",
                listingId,
                Map.of("status", status));
    }

    public static int updateListingNotes(
            int listingId, String notes) throws SQLException {

        Map<String, Object> values = new LinkedHashMap<>();
        values.put("notes", notes);

        return update(
                "phone_listing",
                "listing_id",
                listingId,
                values);
    }

    // the sell form's "What's included" answers. The listing_scores view
    // gives 15 points for each one, so the sustainability score updates by itself.
    public static int updateListingEcoAnswers(
            int listingId, boolean hasCharger, boolean plasticFreePackaging) throws SQLException {

        Map<String, Object> values = new LinkedHashMap<>();
        values.put("has_charger", hasCharger);
        values.put("plastic_free_packaging", plasticFreePackaging);

        return update(
                "phone_listing",
                "listing_id",
                listingId,
                values);
    }

    // --------------------------------------------------
    // CONDITION GRADES AND SCORES
    // --------------------------------------------------

    public static List<Map<String, Object>> getConditionGrades()
            throws SQLException {

        return getAll("condition_grades");
    }

    public static List<Map<String, Object>> getListingScore(int listingId)
            throws SQLException {

        return query(
                "SELECT * FROM listing_scores WHERE listing_id = ?",
                listingId);
    }

    // --------------------------------------------------
    // TEST
    // --------------------------------------------------

    public static void main(String[] args) {
        int testListingId = -1;
    int testUserId = -1;
    String testEmail = "dbmanager_test_" + System.currentTimeMillis()
            + "@example.com";

    int passed = 0;
    int failed = 0;

    System.out.println("====================================");
    System.out.println(" DBManager Test Suite");
    System.out.println("====================================");

    // Helper for reporting individual test results.
    class TestRunner {
        void run(String name, Runnable test) {
            try {
                test.run();
                System.out.println("[PASS] " + name);
            } catch (Exception e) {
                System.out.println("[FAIL] " + name + ": "
                        + e.getMessage());
                throw new RuntimeException(e);
            }
        }
    }

    try {
        // ------------------------------------------
        // CONNECTION AND DATABASE DISCOVERY
        // ------------------------------------------

        try (Connection connection = getConnection()) {
            if (connection.isClosed()) {
                throw new SQLException("Connection is closed.");
            }
        }
        System.out.println("[PASS] Database connection");
        passed++;

        List<String> objects = getDatabaseObjects();

        if (!objects.containsAll(List.of(
                "users", "phone_model", "phone_listing",
                "condition_grades", "listing_scores"))) {
            throw new SQLException("Expected database objects are missing.");
        }

        System.out.println("[PASS] Database object discovery");
        passed++;

        // ------------------------------------------
        // READ TESTS
        // ------------------------------------------

        List<Map<String, Object>> users = getAllUsers();
        if (users.isEmpty()) {
            throw new SQLException("No users found.");
        }
        System.out.println("[PASS] getAllUsers()");
        passed++;

        int existingUserId =
                ((Number) users.get(0).get("user_id")).intValue();

        if (getUserById(existingUserId).isEmpty()) {
            throw new SQLException("User not found by ID.");
        }
        System.out.println("[PASS] getUserById()");
        passed++;

        String existingEmail = (String) users.get(0).get("email");

        if (getUserByEmail(existingEmail).isEmpty()) {
            throw new SQLException("User not found by email.");
        }
        System.out.println("[PASS] getUserByEmail()");
        passed++;

        // Confirm user retrieval does not expose password hashes.
        if (users.get(0).containsKey("password_hash")) {
            throw new SQLException("Password hash was exposed.");
        }
        System.out.println("[PASS] User reads exclude password hashes");
        passed++;

        List<Map<String, Object>> models = getAllPhoneModels();
        if (models.isEmpty()) {
            throw new SQLException("No phone models found.");
        }
        System.out.println("[PASS] getAllPhoneModels()");
        passed++;

        int modelId =
                ((Number) models.get(0).get("model_id")).intValue();

        if (getPhoneModelById(modelId).isEmpty()) {
            throw new SQLException("Phone model not found.");
        }
        System.out.println("[PASS] getPhoneModelById()");
        passed++;

        List<Map<String, Object>> grades = getConditionGrades();
        if (grades.isEmpty()) {
            throw new SQLException("No condition grades found.");
        }
        System.out.println("[PASS] getConditionGrades()");
        passed++;

        List<Map<String, Object>> listings = getAllListings();
        System.out.println("[PASS] getAllListings()");
        passed++;

        List<Map<String, Object>> activeListings = getActiveListings();
        System.out.println("[PASS] getActiveListings()");
        passed++;

        Map<String, List<Map<String, Object>>> allData =
                getAllDatabaseData();

        if (allData.isEmpty()) {
            throw new SQLException("No database data returned.");
        }
        System.out.println("[PASS] getAllDatabaseData()");
        passed++;

        // Test parameterised query.
        if (query("SELECT * FROM users WHERE user_id = ?",
                existingUserId).isEmpty()) {
            throw new SQLException("Parameterised query returned no user.");
        }
        System.out.println("[PASS] query()");
        passed++;

        // Test listing-related reads when sample listings exist.
        if (!listings.isEmpty()) {
            Map<String, Object> listing = listings.get(0);

            testListingId =
                    ((Number) listing.get("listing_id")).intValue();

            if (getListingById(testListingId).isEmpty()) {
                throw new SQLException("Listing not found by ID.");
            }
            System.out.println("[PASS] getListingById()");
            passed++;

            Object sellerValue = listing.get("seller_id");
            int sellerId = ((Number) sellerValue).intValue();

            if (getListingsBySeller(sellerId) == null) {
                throw new SQLException("Seller listings returned null.");
            }
            System.out.println("[PASS] getListingsBySeller()");
            passed++;

            // A score may legitimately be empty for some listings.
            getListingScore(testListingId);
            System.out.println("[PASS] getListingScore() query executes");
            passed++;
        } else {
            System.out.println("[SKIP] Listing-specific read tests: "
                    + "no listings exist.");
        }

        // ------------------------------------------
        // TEMPORARY USER CRUD TESTS
        // ------------------------------------------

        Map<String, Object> newUser = new LinkedHashMap<>();
        newUser.put("email", testEmail);
        newUser.put("display_name", "DBManager Test");
        newUser.put("password_hash", "TEST_ONLY_NOT_A_REAL_PASSWORD");
        newUser.put("account_type", "personal");

        if (insert("users", newUser) != 1) {
            throw new SQLException("Test user insert failed.");
        }

        List<Map<String, Object>> insertedUser =
                query("SELECT user_id FROM users WHERE email = ?",
                        testEmail);

        if (insertedUser.isEmpty()) {
            throw new SQLException("Inserted user could not be retrieved.");
        }

        testUserId = ((Number) insertedUser.get(0).get("user_id"))
                .intValue();

        System.out.println("[PASS] Generic insert()");
        passed++;

        Map<String, Object> updates = new LinkedHashMap<>();
        updates.put("display_name", "DBManager Test Updated");

        if (update("users", "user_id", testUserId, updates) != 1) {
            throw new SQLException("Test user update failed.");
        }

        System.out.println("[PASS] Generic update()");
        passed++;

        // Test that non-primary-key columns are rejected.
        boolean invalidKeyRejected = false;

        try {
            update("users", "email", testEmail, updates);
        } catch (IllegalArgumentException expected) {
            invalidKeyRejected = true;
        }

        if (!invalidKeyRejected) {
            throw new SQLException(
                    "Update accepted a non-primary-key column.");
        }

        System.out.println("[PASS] Update rejects non-primary keys");
        passed++;

        // ------------------------------------------
        // TEMPORARY LISTING UPDATE TESTS
        // ------------------------------------------

        if (!models.isEmpty() && !grades.isEmpty()) {
            int sellerId = existingUserId;
            int gradeId =
                    ((Number) grades.get(0).get("grade_id")).intValue();

            int insertedListing = createListing(
                    sellerId,
                    modelId,
                    gradeId,
                    123.45,
                    "Test Colour",
                    128,
                    90
            );

            if (insertedListing != 1) {
                throw new SQLException(
                        "Could not create temporary listing.");
            }

            // Locate the new listing using its distinctive test values.
            List<Map<String, Object>> testListings = query("""
                    SELECT listing_id
                    FROM phone_listing
                    WHERE seller_id = ?
                      AND model_id = ?
                      AND grade_id = ?
                      AND colour = ?
                      AND price = ?
                    ORDER BY listing_id DESC
                    LIMIT 1
                    """,
                    sellerId, modelId, gradeId, "Test Colour", 123.45);

            if (testListings.isEmpty()) {
                throw new SQLException(
                        "Temporary listing could not be located.");
            }

            testListingId = ((Number) testListings.get(0)
                    .get("listing_id")).intValue();

            if (updateListingPrice(testListingId, 111.11) != 1) {
                throw new SQLException("Listing price update failed.");
            }
            System.out.println("[PASS] updateListingPrice()");
            passed++;

            if (updateListingStatus(testListingId, "withdrawn") != 1) {
                throw new SQLException("Listing status update failed.");
            }
            System.out.println("[PASS] updateListingStatus()");
            passed++;

            if (updateListingNotes(testListingId,
                    "DBManager test note") != 1) {
                throw new SQLException("Listing notes update failed.");
            }
            System.out.println("[PASS] updateListingNotes()");
            passed++;
        } else {
            System.out.println("[SKIP] Listing update tests: "
                    + "no models or condition grades exist.");
        }

    } catch (Exception e) {
        failed++;
        System.err.println("[FAIL] Test suite stopped: " + e.getMessage());
        e.printStackTrace();

    } finally {
        // ------------------------------------------
        // CLEANUP TEST DATA
        // ------------------------------------------

        if (testListingId != -1) {
            try {
                delete("phone_listing", "listing_id", testListingId);
                System.out.println("[CLEANUP] Temporary listing removed.");
            } catch (Exception e) {
                System.err.println("[WARNING] Could not remove test listing: "
                        + e.getMessage());
            }
        }

        if (testUserId != -1) {
            try {
                delete("users", "user_id", testUserId);
                System.out.println("[CLEANUP] Temporary user removed.");
            } catch (Exception e) {
                System.err.println("[WARNING] Could not remove test user: "
                        + e.getMessage());
            }
        }

        System.out.println("\n====================================");
        System.out.println(" Test run finished");
        System.out.println("====================================");
    }
}
}
