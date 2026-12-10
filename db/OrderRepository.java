// U2510250 - Saidjanov Jaxongir
package db;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

final class OrderRepository {
    private static final int MAX_ITEMS = 50;

    RestaurantDatabase.OrderReceipt place(List<RestaurantDatabase.OrderItem> items) {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("Your cart is empty. Add at least one item first.");
        }
        Map<Key, RestaurantDatabase.OrderItem> unique = new LinkedHashMap<>();
        for (RestaurantDatabase.OrderItem item : items) {
            validate(item);
            Key key = new Key(item.type(), item.itemId());
            if (unique.putIfAbsent(key, item) != null) {
                throw new IllegalArgumentException("An item can only appear once in the cart.");
            }
            if (unique.size() > MAX_ITEMS) {
                throw new IllegalArgumentException(
                        "An order can contain at most " + MAX_ITEMS + " different items.");
            }
        }
        return new OrderWriter().save(List.copyOf(unique.values()));
    }

    private static void validate(RestaurantDatabase.OrderItem item) {
        if (item == null || item.type() == null || item.itemId() <= 0
                || item.quantity() < 1 || item.quantity() > 20) {
            throw new IllegalArgumentException("Order items must have a valid product and quantity (1-20).");
        }
    }

    private record Key(RestaurantDatabase.MenuType type, int itemId) {}
}
