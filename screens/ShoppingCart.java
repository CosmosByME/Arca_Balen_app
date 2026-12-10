// U2510245 - Egamov Muhammad
package screens;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import db.RestaurantDatabase.MenuType;
import db.RestaurantDatabase.OrderItem;

final class ShoppingCart {
    private static final int MAX_QUANTITY = 20;
    private static final int MAX_PRODUCTS = 50;
    private final Map<Key, Entry> entries = new LinkedHashMap<>();

    void add(Product product, int quantity) {
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be between 1 and " + MAX_QUANTITY + ".");
        }
        Key key = new Key(product.type(), product.id());
        Entry entry = entries.get(key);
        int nextQuantity = quantity + (entry == null ? 0 : entry.quantity);
        if (entry == null && entries.size() >= MAX_PRODUCTS) {
            throw new IllegalArgumentException("An order can contain at most " + MAX_PRODUCTS + " different items.");
        }
        if (nextQuantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("You can order at most " + MAX_QUANTITY + " of one item.");
        }
        if (entry == null) {
            entries.put(key, new Entry(product, quantity));
        } else {
            entry.quantity = nextQuantity;
        }
    }

    void refreshProducts(List<Product> products) {
        for (Product product : products) {
            Entry entry = entries.get(new Key(product.type(), product.id()));
            if (entry != null) {
                entry.product = product;
            }
        }
    }

    void remove(Entry entry) {
        entries.remove(new Key(entry.product.type(), entry.product.id()));
    }

    List<Entry> entries() {
        return new ArrayList<>(entries.values());
    }

    List<OrderItem> orderItems() {
        return entries.entrySet().stream()
                .map(item -> new OrderItem(item.getKey().type, item.getKey().id, item.getValue().quantity))
                .toList();
    }

    BigDecimal total() {
        return entries.values().stream().map(Entry::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    void clear() {
        entries.clear();
    }

    record Product(MenuType type, int id, String name, BigDecimal price, Integer calories) {
        @Override
        public String toString() {
            String category = type == MenuType.FOOD ? "Food" : "Drink";
            return category + " - " + name + " - " + price.toPlainString();
        }
    }

    static final class Entry {
        private Product product;
        private int quantity;

        private Entry(Product product, int quantity) {
            this.product = product;
            this.quantity = quantity;
        }

        BigDecimal subtotal() {
            return product.price().multiply(BigDecimal.valueOf(quantity));
        }

        @Override
        public String toString() {
            return quantity + " x " + product.name() + " - " + subtotal().toPlainString();
        }
    }

    private record Key(MenuType type, int id) {}
}
