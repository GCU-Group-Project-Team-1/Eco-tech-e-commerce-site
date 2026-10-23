
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DBManager {

    private static final String URL =
            "jdbc:mariadb://localhost:3306/ecoo";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    // Opens a database connection.
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Executes a SELECT query and returns its rows as a list of maps.
    private static List<Map<String, Object>> query(
            String sql, Object... parameters) throws SQLException {

        List<Map<String, Object>> rows = new ArrayList<>();

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (int i = 0; i < parameters.length; i++) {
                statement.setObject(i + 1, parameters[i]);
            }

            try (ResultSet results = statement.executeQuery()) {
                ResultSetMetaData metadata = results.getMetaData();
                int columnCount = metadata.getColumnCount();

                while (results.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();

                    for (int i = 1; i <= columnCount; i++) {
                        row.put(metadata.getColumnLabel(i),
                                results.getObject(i));
                    }

                    rows.add(row);
                }
            }
        }

        return rows;
    }

    // Executes INSERT, UPDATE or DELETE statements.
    private static int executeUpdate(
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

    // USERS

    public static List<Map<String, Object>> getAllUsers()
            throws SQLException {
        return query("""
                SELECT user_id, email, display_name,
                       account_type, is_admin, joined_at
                FROM users
                ORDER BY user_id
                """);
    }

    public static List<Map<String, Object>> getUserById(int userId)
            throws SQLException {
        return query("""
                SELECT user_id, email, display_name,
                       account_type, is_admin, joined_at
                FROM users
                WHERE user_id = ?
                """, userId);
    }

    public static List<Map<String, Object>> getUserByEmail(String email)
            throws SQLException {
        return query("""
                SELECT user_id, email, display_name,
                       account_type, is_admin, joined_at
                FROM users
                WHERE email = ?
                """, email);
    }

    // Supply a securely generated password hash, never a plain password.
    public static int createUser(
            String email, String displayName, String passwordHash,
            String accountType) throws SQLException {

        return executeUpdate("""
                INSERT INTO users
                    (email, display_name, password_hash, account_type)
                VALUES (?, ?, ?, ?)
                """, email, displayName, passwordHash, accountType);
    }

    public static int updateUser(
            int userId, String email, String displayName,
            String accountType) throws SQLException {

        return executeUpdate("""
                UPDATE users
                SET email = ?, display_name = ?, account_type = ?
                WHERE user_id = ?
                """, email, displayName, accountType, userId);
    }

    public static int deleteUser(int userId) throws SQLException {
        return executeUpdate(
                "DELETE FROM users WHERE user_id = ?", userId);
    }

    // PHONE MODELS

    public static List<Map<String, Object>> getAllPhoneModels()
            throws SQLException {
        return query("""
                SELECT *
                FROM phone_model
                ORDER BY brand, model_name
                """);
    }

    public static List<Map<String, Object>> getPhoneModelById(int modelId)
            throws SQLException {
        return query(
                "SELECT * FROM phone_model WHERE model_id = ?", modelId);
    }

    // PHONE LISTINGS

    public static List<Map<String, Object>> getActiveListings()
            throws SQLException {
        return query("""
                SELECT pl.*, pm.brand, pm.model_name, cg.name AS grade_name
                FROM phone_listing pl
                JOIN phone_model pm ON pl.model_id = pm.model_id
                JOIN condition_grades cg ON pl.grade_id = cg.grade_id
                WHERE pl.status = 'active'
                ORDER BY pl.created_at DESC
                """);
    }

    public static List<Map<String, Object>> getListingById(int listingId)
            throws SQLException {
        return query("""
                SELECT pl.*, pm.brand, pm.model_name, cg.name AS grade_name
                FROM phone_listing pl
                JOIN phone_model pm ON pl.model_id = pm.model_id
                JOIN condition_grades cg ON pl.grade_id = cg.grade_id
                WHERE pl.listing_id = ?
                """, listingId);
    }

    public static List<Map<String, Object>> getListingsBySeller(int sellerId)
            throws SQLException {
        return query("""
                SELECT *
                FROM phone_listing
                WHERE seller_id = ?
                ORDER BY created_at DESC
                """, sellerId);
    }

    public static int createListing(
            int sellerId, int modelId, int gradeId,
            double price, String colour, int storageGb,
            int batteryHealthPct) throws SQLException {

        return executeUpdate("""
                INSERT INTO phone_listing
                    (seller_id, model_id, grade_id, price,
                     colour, storage_gb, battery_health_pct)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """, sellerId, modelId, gradeId, price,
                colour, storageGb, batteryHealthPct);
    }

    public static int updateListingPrice(
            int listingId, double price) throws SQLException {
        return executeUpdate("""
                UPDATE phone_listing
                SET price = ?
                WHERE listing_id = ?
                """, price, listingId);
    }

    public static int updateListingStatus(
            int listingId, String status) throws SQLException {
        return executeUpdate("""
                UPDATE phone_listing
                SET status = ?
                WHERE listing_id = ?
                """, status, listingId);
    }

    // CONDITION GRADES

    public static List<Map<String, Object>> getConditionGrades()
            throws SQLException {
        return query("SELECT * FROM condition_grades ORDER BY grade_id");
    }

    // COUNTRIES

    public static List<Map<String, Object>> getCountries()
            throws SQLException {
        return query("SELECT * FROM countries ORDER BY name");
    }

    // COMPONENTS

    public static List<Map<String, Object>> getComponentsByModel(int modelId)
            throws SQLException {
        return query("""
                SELECT *
                FROM components
                WHERE model_id = ?
                ORDER BY component
                """, modelId);
    }

    // REPAIR INFORMATION

    public static List<Map<String, Object>> getRepairsByModel(int modelId)
            throws SQLException {
        return query("""
                SELECT *
                FROM repair_information
                WHERE model_id = ?
                ORDER BY repair_type
                """, modelId);
    }

    // SUSTAINABILITY SCORES

    public static List<Map<String, Object>> getListingScore(int listingId)
            throws SQLException {
        return query("""
                SELECT *
                FROM listing_scores
                WHERE listing_id = ?
                """, listingId);
    }

    // BIDS

    public static List<Map<String, Object>> getBidsByListing(int listingId)
            throws SQLException {
        return query("""
                SELECT b.bid_id, b.listing_id, b.bidder_id,
                       b.bid_amount, b.bid_time, u.display_name
                FROM bid b
                JOIN users u ON b.bidder_id = u.user_id
                WHERE b.listing_id = ?
                ORDER BY b.bid_amount DESC
                """, listingId);
    }

    public static int placeBid(
            int listingId, int bidderId, double amount)
            throws SQLException {
        return executeUpdate("""
                INSERT INTO bid (listing_id, bidder_id, bid_amount, bid_time)
                VALUES (?, ?, ?, CURRENT_TIME)
                """, listingId, bidderId, amount);
    }

    // Temporary test entry point; remove when integrated into the app.
    public static void main(String[] args) {
        try {
            System.out.println("Successfully connected to ecoo.");

            for (Map<String, Object> user : getAllUsers()) {
                System.out.println(user);
            }
        } catch (SQLException e) {
            System.err.println("Database operation failed:");
            e.printStackTrace();
        }
    }
}
