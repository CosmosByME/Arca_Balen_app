// U2510107 - Jurayev Abdurrahmon
package assistant;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import db.RestaurantDatabase;
import db.RestaurantDatabase.MenuRow;
import db.RestaurantDatabase.MenuType;
import db.RestaurantDatabase.OrderItem;

public final class RestaurantContextProvider {
    private static final int MAX_MENU_ITEMS = 100;
    private static final int MAX_CART_ITEMS = 50;
    private static final int MAX_QUANTITY = 20;
    private static final int MAX_CONTEXT_LENGTH = 32_000;

    private final RestaurantDatabase database;

    public RestaurantContextProvider(RestaurantDatabase database) {
        this.database = database;
    }

    public String createContext(List<OrderItem> cartItems) {
        if (cartItems == null || cartItems.size() > MAX_CART_ITEMS) {
            throw new IllegalArgumentException("The cart contains too many items.");
        }

        List<MenuRow> food = database.listMenu(MenuType.FOOD);
        List<MenuRow> drinks = database.listMenu(MenuType.DRINK);
        Map<ItemKey, MenuRow> menuById = new LinkedHashMap<>();
        food.forEach(item -> menuById.put(new ItemKey(MenuType.FOOD, item.id), item));
        drinks.forEach(item -> menuById.put(new ItemKey(MenuType.DRINK, item.id), item));

        StringBuilder context = new StringBuilder("Available menu items (price as configured):\n");
        int menuCount = food.size() + drinks.size();
        int remaining = MAX_MENU_ITEMS;
        remaining = appendMenu(context, "Food", food, remaining);
        appendMenu(context, "Drinks", drinks, remaining);
        if (menuCount > MAX_MENU_ITEMS) {
            context.append("Menu context includes the first ")
                    .append(MAX_MENU_ITEMS).append(" of ").append(menuCount).append(" items.\n");
        }

        context.append("\nCurrent cart:\n");
        if (cartItems.isEmpty()) {
            context.append("Cart is empty.\n");
            return checkedContext(context);
        }

        Map<ItemKey, Boolean> seen = new LinkedHashMap<>();
        BigDecimal cartTotal = BigDecimal.ZERO;
        for (OrderItem cartItem : cartItems) {
            if (cartItem == null || cartItem.type() == null || cartItem.itemId() <= 0
                    || cartItem.quantity() < 1 || cartItem.quantity() > MAX_QUANTITY) {
                throw new IllegalArgumentException("The cart contains an invalid item or quantity.");
            }
            ItemKey key = new ItemKey(cartItem.type(), cartItem.itemId());
            if (seen.putIfAbsent(key, Boolean.TRUE) != null) {
                throw new IllegalArgumentException("The cart contains a duplicate item.");
            }
            MenuRow menuItem = menuById.get(key);
            if (menuItem == null) {
                throw new IllegalArgumentException(
                        "A cart item is no longer on the menu. Remove it from your cart and try again.");
            }
            BigDecimal lineTotal = menuItem.price.multiply(BigDecimal.valueOf(cartItem.quantity()));
            cartTotal = cartTotal.add(lineTotal);
            context.append("- ").append(typeName(cartItem.type())).append(" | ")
                    .append(oneLine(menuItem.name)).append(" | Quantity: ").append(cartItem.quantity())
                    .append(" | Unit price: ").append(menuItem.price.toPlainString())
                    .append(" | Subtotal: ").append(lineTotal.toPlainString()).append('\n');
        }
        context.append("Cart total: ").append(cartTotal.toPlainString()).append('\n');
        return checkedContext(context);
    }

    private static String checkedContext(StringBuilder context) {
        if (context.length() > MAX_CONTEXT_LENGTH) {
            throw new IllegalStateException("The menu and cart are too large to include in Claude's context.");
        }
        return context.toString();
    }

    private static int appendMenu(StringBuilder context, String heading, List<MenuRow> items, int remaining) {
        context.append(heading).append(":\n");
        if (items.isEmpty()) {
            context.append("- No items.\n");
            return remaining;
        }
        int count = Math.min(items.size(), remaining);
        for (int i = 0; i < count; i++) {
            MenuRow item = items.get(i);
            context.append("- #").append(item.id).append(" | ").append(oneLine(item.name))
                    .append(" | Price: ").append(item.price.toPlainString());
            if (item.calories != null) {
                context.append(" | Calories: ").append(item.calories).append(" kcal");
            }
            context.append('\n');
        }
        return remaining - count;
    }

    private static String typeName(MenuType type) {
        return type == MenuType.FOOD ? "Food" : "Drink";
    }

    private static String oneLine(String value) {
        return value.replace('\n', ' ').replace('\r', ' ').replace('\t', ' ');
    }

    private record ItemKey(MenuType type, int id) {}
}
