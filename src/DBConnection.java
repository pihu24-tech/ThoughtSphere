import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * DBConnection - Handles JDBC Connection to MySQL Database
 */
public class DBConnection {
    // Database Configuration
    private static final String URL = "jdbc:mysql://localhost:3306/thoughtsphere_db";
    private static final String USER = "root";
    private static final String PASSWORD = "root";

    public static Connection getConnection() {
        Connection conn = null;
        try {
            // 1. Load MySQL JDBC Driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // 2. Establish Connection
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.out.println("[INFO] MySQL JDBC Driver not in classpath. (Running in Demo Mode)");
        } catch (SQLException e) {
            System.out.println("[INFO] MySQL Server offline. (Running in Demo Mode)");
        }
        return conn;
    }
}
