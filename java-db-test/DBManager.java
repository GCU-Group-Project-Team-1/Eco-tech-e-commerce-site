import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;





public class DBManager {
   private static final String URL =
            "jdbc:mariadb://localhost:3306/phone_data";

    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void listUsers() {
    String sql = "SELECT user_id, email, display_name FROM users";

    try (Connection connection = getConnection();
         var statement = connection.createStatement();
         var results = statement.executeQuery(sql)) {

        while (results.next()) {
            System.out.println(
                results.getInt("user_id") + " | " +
                results.getString("email") + " | " +
                results.getString("display_name")
            );
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }
}

    public static void main(String[] args) {
        try (Connection connection = getConnection()) {
            System.out.println("Successfully connected to phone_data!");
            listUsers();
        } 
        catch (SQLException e) {
            System.err.println("Database connection failed:");
            e.printStackTrace();
        }
    } 
}
