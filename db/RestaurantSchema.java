// U2510250 - Saidjanov Jaxongir
package db;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

final class RestaurantSchema {
    private RestaurantSchema() {}

    static void initialize() throws SQLException {
        DatabaseConfig.initializeDatabase();
        try (Connection connection = DatabaseConfig.connect();
             Statement statement = connection.createStatement()) {
            createPeopleTables(statement);
            createMenuTable(statement);
            createOrderTables(statement);
        }
    }

    private static void createPeopleTables(Statement statement) throws SQLException {
        for (RestaurantDatabase.People people : RestaurantDatabase.People.values()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS " + people.table
                    + " (id INT PRIMARY KEY, name VARCHAR(100) NOT NULL) CHARACTER SET utf8mb4");
        }
    }

    private static void createMenuTable(Statement statement) throws SQLException {
        statement.executeUpdate("CREATE TABLE IF NOT EXISTS restaurant_menu_items ("
                + "item_type VARCHAR(5) NOT NULL, id INT NOT NULL, name VARCHAR(100) NOT NULL, "
                + "price DECIMAL(19, 4) NOT NULL, calories INT, PRIMARY KEY (item_type, id)) "
                + "CHARACTER SET utf8mb4");
    }

    private static void createOrderTables(Statement statement) throws SQLException {
        statement.executeUpdate("CREATE TABLE IF NOT EXISTS restaurant_orders ("
                + "id BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "total DECIMAL(19, 4) NOT NULL)");
        statement.executeUpdate("CREATE TABLE IF NOT EXISTS restaurant_order_items ("
                + "id BIGINT AUTO_INCREMENT PRIMARY KEY, order_id BIGINT NOT NULL, "
                + "item_type VARCHAR(5) NOT NULL, item_id INT NOT NULL, "
                + "item_name VARCHAR(100) NOT NULL, unit_price DECIMAL(19, 4) NOT NULL, "
                + "quantity INT NOT NULL, "
                + "FOREIGN KEY (order_id) REFERENCES restaurant_orders(id)) CHARACTER SET utf8mb4");
    }
}
