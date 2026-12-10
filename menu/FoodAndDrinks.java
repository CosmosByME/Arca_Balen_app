// U2510229 - Sodiqov Abdujalil
package menu;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import db.RestaurantDatabase;
import db.RestaurantDatabase.MenuRow;
import db.RestaurantDatabase.MenuType;

public final class FoodAndDrinks {
    private final RestaurantDatabase database;

    public FoodAndDrinks(RestaurantDatabase database) {
        this.database = database;
    }

    public void addFood(int id, String name, BigDecimal price) {
        add(MenuType.FOOD, id, name, price, null);
    }

    public void addFood(int id, String name, BigDecimal price, int calories) {
        add(MenuType.FOOD, id, name, price, calories);
    }

    public void updateFood(int id, String name, BigDecimal price) {
        database.updateMenuItem(MenuType.FOOD, id, cleanName(name), price);
    }

    public void updateFood(int id, String name, BigDecimal price, int calories) {
        database.updateMenuItem(MenuType.FOOD, id, cleanName(name), price, calories);
    }

    public void deleteFood(int id) {
        database.deleteMenuItem(MenuType.FOOD, id);
    }

    public List<MenuItem> listFood() {
        return list(MenuType.FOOD);
    }

    public void addDrink(int id, String name, BigDecimal price, int calories) {
        add(MenuType.DRINK, id, name, price, calories);
    }

    public void updateDrink(int id, String name, BigDecimal price, int calories) {
        database.updateMenuItem(MenuType.DRINK, id, cleanName(name), price, calories);
    }

    public void deleteDrink(int id) {
        database.deleteMenuItem(MenuType.DRINK, id);
    }

    public List<MenuItem> listDrinks() {
        return list(MenuType.DRINK);
    }

    private void add(MenuType type, int id, String name, BigDecimal price, Integer calories) {
        database.addMenuItem(type, id, cleanName(name), price, calories);
    }

    private List<MenuItem> list(MenuType type) {
        List<MenuItem> items = new ArrayList<>();
        for (MenuRow row : database.listMenu(type)) {
            items.add(new MenuItem(row.id, row.name, row.price, row.calories));
        }
        return items;
    }

    private static String cleanName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be empty.");
        }
        return name.strip();
    }

    public static final class MenuItem extends MenuItemInfo {
        private MenuItem(int id, String name, BigDecimal price, Integer calories) {
            super(id, name, price, calories);
        }
    }
}
