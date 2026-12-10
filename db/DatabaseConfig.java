// U2510250 - Saidjanov Jaxongir
package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseConfig {
    public static final String DATABASE_NAME = "restaurant_db";

    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String USER = "root";
    private static final String PASSWORD = "Qwerty2007@";

    private DatabaseConfig() {
    }

    public static void initializeDatabase() throws SQLException {
        try (Connection connection = DriverManager.getConnection(SERVER_URL, USER, PASSWORD);
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME);
        }
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(SERVER_URL + DATABASE_NAME, USER, PASSWORD);
    }
}
