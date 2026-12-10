// U2510250 - Saidjanov Jaxongir
package db;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public final class RestaurantDatabase {
    public record OrderItem(MenuType type, int itemId, int quantity) {}
    public record OrderReceipt(long orderId, BigDecimal total) {}

    public enum People {
        ADMINS("restaurant_admins"),
        CUSTOMERS("restaurant_customers");

        final String table;

        People(String table) {
            this.table = table;
        }
    }

    public enum MenuType {
        FOOD("Food", "food item"),
        DRINK("Drink", "drink");

        final String label;
        final String description;

        MenuType(String label, String description) {
            this.label = label;
            this.description = description;
        }
    }

    public static final class MenuRow {
        public final int id;
        public final String name;
        public final BigDecimal price;
        public final Integer calories;

        MenuRow(int id, String name, BigDecimal price, Integer calories) {
            this.id = id;
            this.name = name;
            this.price = price;
            this.calories = calories;
        }
    }

    private final MenuRepository menu = new MenuRepository();
    private final PeopleRepository people = new PeopleRepository();
    private final OrderRepository orders = new OrderRepository();

    public void initialize() throws SQLException {
        RestaurantSchema.initialize();
    }

    public Map<Integer, String> listPeople(People people) {
        return this.people.list(people);
    }

    public void updateCustomer(int id, String name) {
        people.updateCustomer(id, name);
    }

    public void deleteCustomer(int id) {
        people.deleteCustomer(id);
    }

    public void addMenuItem(MenuType type, int id, String name, BigDecimal price, Integer calories) {
        menu.add(type, id, name, price, calories);
    }

    public void updateMenuItem(MenuType type, int id, String name, BigDecimal price, int calories) {
        menu.update(type, id, name, price, calories);
    }

    public void updateMenuItem(MenuType type, int id, String name, BigDecimal price) {
        menu.update(type, id, name, price);
    }

    public void deleteMenuItem(MenuType type, int id) {
        menu.delete(type, id);
    }

    public List<MenuRow> listMenu(MenuType type) {
        return menu.list(type);
    }

    public OrderReceipt placeOrder(List<OrderItem> items) {
        return orders.place(items);
    }

    static IllegalStateException databaseError(SQLException error) {
        return new IllegalStateException(
                "Could not complete the MySQL operation. Check the database connection.", error);
    }
}
