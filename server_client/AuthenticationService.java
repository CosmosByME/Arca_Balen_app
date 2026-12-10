// U2410015 - Abdusamatov Muslim
package server_client;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import db.DatabaseConfig;
import db.RestaurantDatabase;

final class AuthenticationService {
    void initialize() throws SQLException {
        new RestaurantDatabase().initialize();
        try (Connection connection = DatabaseConfig.connect();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS messages (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        client VARCHAR(100),
                        text TEXT,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS users (
                        id INT AUTO_INCREMENT PRIMARY KEY,
                        username VARCHAR(50) UNIQUE NOT NULL,
                        password VARCHAR(100) NOT NULL,
                        role VARCHAR(10) NOT NULL
                    )
                    """);
            statement.executeUpdate("""
                    INSERT IGNORE INTO users (username, password, role) VALUES
                        ('admin', 'admin123', 'ADMIN'),
                        ('client', 'client123', 'CLIENT')
                    """);
        }
    }

    String login(String username, String password) throws SQLException {
        String sql = "SELECT role FROM users WHERE username = ? AND password = ?";
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("role") : null;
            }
        }
    }

    boolean register(String username, String password) throws SQLException {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, 'CLIENT')";
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            statement.setString(2, password);
            statement.executeUpdate();
            return true;
        } catch (SQLException error) {
            if (error.getErrorCode() == 1062) {
                return false;
            }
            throw error;
        }
    }

    void saveMessage(String username, String text) throws SQLException {
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(
                     "INSERT INTO messages (client, text) VALUES (?, ?)")) {
            statement.setString(1, username);
            statement.setString(2, text);
            statement.executeUpdate();
        }
    }

    static boolean validCredentials(String username, String password) {
        return username != null && !username.isBlank() && username.length() <= 50
                && username.chars().noneMatch(Character::isWhitespace)
                && password != null && !password.isBlank() && password.length() <= 100
                && password.indexOf('\n') < 0 && password.indexOf('\r') < 0;
    }
}
