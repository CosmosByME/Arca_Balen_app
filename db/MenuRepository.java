// U2510250 - Saidjanov Jaxongir
package db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

final class MenuRepository {
    void add(RestaurantDatabase.MenuType type, int id, String name,
             BigDecimal price, Integer calories) {
        checkId(id);
        checkPrice(price);
        checkCalories(calories);
        write("INSERT INTO restaurant_menu_items (item_type, id, name, price, calories) VALUES (?, ?, ?, ?, ?)",
                duplicate(type.label, id), null, type.name(), id, cleanName(name), price, calories);
    }

    void update(RestaurantDatabase.MenuType type, int id, String name,
                BigDecimal price, int calories) {
        checkPrice(price);
        checkCalories(calories);
        write("UPDATE restaurant_menu_items SET name = ?, price = ?, calories = ? "
                        + "WHERE item_type = ? AND id = ?",
                null, missing(type.description, id), cleanName(name), price, calories, type.name(), id);
    }

    void update(RestaurantDatabase.MenuType type, int id, String name, BigDecimal price) {
        checkPrice(price);
        write("UPDATE restaurant_menu_items SET name = ?, price = ? WHERE item_type = ? AND id = ?",
                null, missing(type.description, id), cleanName(name), price, type.name(), id);
    }

    void delete(RestaurantDatabase.MenuType type, int id) {
        write("DELETE FROM restaurant_menu_items WHERE item_type = ? AND id = ?",
                null, missing(type.description, id), type.name(), id);
    }

    List<RestaurantDatabase.MenuRow> list(RestaurantDatabase.MenuType type) {
        String sql = "SELECT id, name, price, calories FROM restaurant_menu_items "
                + "WHERE item_type = ? ORDER BY id";
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, type.name());
            try (ResultSet results = statement.executeQuery()) {
                List<RestaurantDatabase.MenuRow> items = new ArrayList<>();
                while (results.next()) {
                    items.add(new RestaurantDatabase.MenuRow(results.getInt("id"),
                            results.getString("name"), results.getBigDecimal("price"),
                            results.getObject("calories", Integer.class)));
                }
                return items;
            }
        } catch (SQLException error) {
            throw RestaurantDatabase.databaseError(error);
        }
    }

    private static void write(String sql, String duplicate, String missing, Object... values) {
        try (Connection connection = DatabaseConfig.connect();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 0; i < values.length; i++) {
                if (values[i] == null) {
                    statement.setNull(i + 1, Types.INTEGER);
                } else {
                    statement.setObject(i + 1, values[i]);
                }
            }
            if (statement.executeUpdate() == 0 && missing != null) {
                throw new IllegalArgumentException(missing);
            }
        } catch (SQLException error) {
            if (duplicate != null && error.getErrorCode() == 1062) {
                throw new IllegalArgumentException(duplicate);
            }
            throw RestaurantDatabase.databaseError(error);
        }
    }

    private static void checkId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be a positive whole number.");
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

    private static void checkPrice(BigDecimal price) {
        if (price == null || price.signum() < 0) {
            throw new IllegalArgumentException("Price must be zero or greater.");
        }
        if (price.compareTo(new BigDecimal("1000000000000000")) >= 0
                || price.stripTrailingZeros().scale() > 4) {
            throw new IllegalArgumentException("Price must have at most 15 whole digits and 4 decimal places.");
        }
    }

    private static void checkCalories(Integer calories) {
        if (calories != null && calories < 0) {
            throw new IllegalArgumentException("Calories must be zero or greater.");
        }
    }

    private static String duplicate(String type, int id) {
        return type + " with ID " + id + " already exists.";
    }

    private static String missing(String type, int id) {
        return "No " + type + " with ID " + id + " was found.";
    }
}
