// U2510107 - Jurayev Abdurrahmon
package admin;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import db.RestaurantDatabase;
import menu.FoodAndDrinks;

public final class Admin {
    private final RestaurantDatabase database;
    private final FoodAndDrinks menu;

    public Admin(RestaurantDatabase database) {
        this.database = database;
        this.menu = new FoodAndDrinks(database);
    }

    public Map<Integer, String> listAdmins() {
        return database.listPeople(RestaurantDatabase.People.ADMINS);
    }

    public Map<Integer, String> listCustomers() {
        return database.listPeople(RestaurantDatabase.People.CUSTOMERS);
    }

    public void updateCustomer(int id, String name) {
        database.updateCustomer(id, name);
    }

    public void deleteCustomer(int id) {
        database.deleteCustomer(id);
    }

    public void addFood(int id, String name, BigDecimal price) {
        menu.addFood(id, name, price);
    }

    public void addFood(int id, String name, BigDecimal price, int calories) {
        menu.addFood(id, name, price, calories);
    }

    public void updateFood(int id, String name, BigDecimal price) {
        menu.updateFood(id, name, price);
    }

    public void updateFood(int id, String name, BigDecimal price, int calories) {
        menu.updateFood(id, name, price, calories);
    }

    public void deleteFood(int id) {
        menu.deleteFood(id);
    }

    public List<FoodAndDrinks.MenuItem> listFood() {
        return menu.listFood();
    }

    public void addDrink(int id, String name, BigDecimal price, int calories) {
        menu.addDrink(id, name, price, calories);
    }

    public void updateDrink(int id, String name, BigDecimal price, int calories) {
        menu.updateDrink(id, name, price, calories);
    }

    public void deleteDrink(int id) {
        menu.deleteDrink(id);
    }

    public List<FoodAndDrinks.MenuItem> listDrinks() {
        return menu.listDrinks();
    }
}
