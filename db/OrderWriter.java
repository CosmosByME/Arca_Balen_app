// U2510250 - Saidjanov Jaxongir
package db;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

final class OrderWriter {
    RestaurantDatabase.OrderReceipt save(List<RestaurantDatabase.OrderItem> items) {
        try (Connection connection = DatabaseConfig.connect()) {
            connection.setAutoCommit(false);
            try {
                List<StoredItem> stored = readItems(connection, items);
                BigDecimal total = total(stored);
                long orderId = insertOrder(connection, total);
                insertItems(connection, orderId, stored);
                connection.commit();
                return new RestaurantDatabase.OrderReceipt(orderId, total);
            } catch (SQLException | RuntimeException error) {
                rollback(connection, error);
                if (error instanceof SQLException sqlError) {
                    throw RestaurantDatabase.databaseError(sqlError);
                }
                throw error;
            }
        } catch (SQLException error) {
            throw RestaurantDatabase.databaseError(error);
        }
    }

    private static List<StoredItem> readItems(
            Connection connection, List<RestaurantDatabase.OrderItem> items) throws SQLException {
        String sql = "SELECT name, price FROM restaurant_menu_items "
                + "WHERE item_type = ? AND id = ? FOR UPDATE";
        List<StoredItem> stored = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (RestaurantDatabase.OrderItem item : items) {
                statement.setString(1, item.type().name());
                statement.setInt(2, item.itemId());
                try (ResultSet result = statement.executeQuery()) {
                    if (!result.next()) {
                        throw new IllegalArgumentException(
                                "A menu item in your cart is no longer available. Remove it and try again.");
                    }
                    stored.add(new StoredItem(item, result.getString("name"), result.getBigDecimal("price")));
                }
            }
        }
        return stored;
    }

    private static BigDecimal total(List<StoredItem> items) {
        BigDecimal total = BigDecimal.ZERO;
        for (StoredItem item : items) {
            total = total.add(item.price().multiply(BigDecimal.valueOf(item.order().quantity())));
            if (total.compareTo(new BigDecimal("1000000000000000")) >= 0) {
                throw new IllegalArgumentException("The order total is too large.");
            }
        }
        return total;
    }

    private static long insertOrder(Connection connection, BigDecimal total) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "INSERT INTO restaurant_orders (total) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
            statement.setBigDecimal(1, total);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("The database did not return an order ID.");
                }
                return keys.getLong(1);
            }
        }
    }

    private static void insertItems(Connection connection, long orderId, List<StoredItem> items)
            throws SQLException {
        String sql = "INSERT INTO restaurant_order_items "
                + "(order_id, item_type, item_id, item_name, unit_price, quantity) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (StoredItem item : items) {
                statement.setLong(1, orderId);
                statement.setString(2, item.order().type().name());
                statement.setInt(3, item.order().itemId());
                statement.setString(4, item.name());
                statement.setBigDecimal(5, item.price());
                statement.setInt(6, item.order().quantity());
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private static void rollback(Connection connection, Exception error) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            error.addSuppressed(rollbackError);
        }
    }

    private record StoredItem(RestaurantDatabase.OrderItem order, String name, BigDecimal price) {}
}
