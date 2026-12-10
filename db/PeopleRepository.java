// U2510250 - Saidjanov Jaxongir
package db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

final class PeopleRepository {
    Map<Integer, String> list(RestaurantDatabase.People people) {
        String sql = "SELECT id, name FROM " + people.table + " ORDER BY id";
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet results = statement.executeQuery()) {
            Map<Integer, String> names = new LinkedHashMap<>();
            while (results.next()) {
                names.put(results.getInt("id"), results.getString("name"));
            }
            return names;
        } catch (SQLException error) {
            throw RestaurantDatabase.databaseError(error);
        }
    }

    void updateCustomer(int id, String name) {
        write("UPDATE restaurant_customers SET name = ? WHERE id = ?",
                "No customer with ID " + id + " was found.", cleanName(name), id);
    }

    void deleteCustomer(int id) {
        write("DELETE FROM restaurant_customers WHERE id = ?",
                "No customer with ID " + id + " was found.", id);
    }

    private void write(String sql, String missing, Object... values) {
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                statement.setObject(i + 1, values[i]);
            }
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException(missing);
            }
        } catch (SQLException error) {
            throw RestaurantDatabase.databaseError(error);
        }
    }

    private static String cleanName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        String cleaned = name.strip();
        if (cleaned.codePointCount(0, cleaned.length()) > 100) {
            throw new IllegalArgumentException("Name must be at most 100 characters.");
        }
        return cleaned;
    }
}
