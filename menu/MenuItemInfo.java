// U2510229 - Sodiqov Abdujalil
package menu;

import java.math.BigDecimal;

public class MenuItemInfo {
    private final int id;
    private final String name;
    private final BigDecimal price;
    private final Integer calories;

    MenuItemInfo(int id, String name, BigDecimal price, Integer calories) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.calories = calories;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getCalories() {
        return calories;
    }

    @Override
    public String toString() {
        String details = calories == null ? "" : " - " + calories + " kcal";
        return name + " - " + price.toPlainString() + details;
    }
}
