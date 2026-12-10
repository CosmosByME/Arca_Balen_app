// U2510245 - Egamov Muhammad
package screens;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.BiConsumer;

import admin.Admin;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import menu.FoodAndDrinks.MenuItem;

final class AdminMenuTab extends Tab {
    private final Admin admin;
    private final boolean drinks;
    private final BiConsumer<String, Boolean> report;
    private final ListView<MenuItem> items = new ListView<>();
    private final TextField id = new TextField();
    private final TextField name = new TextField();
    private final TextField price = new TextField();
    private final TextField calories = new TextField();

    AdminMenuTab(String title, Admin admin, boolean drinks, BiConsumer<String, Boolean> report) {
        super(title);
        this.admin = admin;
        this.drinks = drinks;
        this.report = report;
        setClosable(false);
        items.setPlaceholder(new Label("No " + title.toLowerCase() + " items yet."));
        id.setPromptText("ID");
        name.setPromptText("Name");
        price.setPromptText("Price");
        calories.setPromptText(drinks ? "Calories (required)" : "Calories (optional)");
        items.getSelectionModel().selectedItemProperty().addListener((observable, old, selected) -> show(selected));

        Button add = new Button("Add item");
        add.setOnAction(event -> perform(this::addItem, title + " item added."));
        Button update = new Button("Update selected");
        update.setOnAction(event -> perform(this::updateItem, title + " item updated."));
        Button delete = new Button("Delete selected");
        delete.setOnAction(event -> perform(this::deleteItem, title + " item deleted."));

        VBox content = new VBox(10, items, new HBox(8, id, name, price, calories),
                new HBox(8, add, update, delete));
        content.setPadding(new Insets(16));
        setContent(content);
        refresh();
    }

    private void addItem() {
        int itemId = readInteger(id, "ID");
        String itemName = name.getText();
        BigDecimal itemPrice = readPrice();
        if (drinks) {
            admin.addDrink(itemId, itemName, itemPrice, readInteger(calories, "calories"));
        } else if (calories.getText().isBlank()) {
            admin.addFood(itemId, itemName, itemPrice);
        } else {
            admin.addFood(itemId, itemName, itemPrice, readInteger(calories, "calories"));
        }
        clearFields();
    }

    private void updateItem() {
        int itemId = readInteger(id, "ID");
        String itemName = name.getText();
        BigDecimal itemPrice = readPrice();
        if (drinks) {
            admin.updateDrink(itemId, itemName, itemPrice, readInteger(calories, "calories"));
        } else if (calories.getText().isBlank()) {
            admin.updateFood(itemId, itemName, itemPrice);
        } else {
            admin.updateFood(itemId, itemName, itemPrice, readInteger(calories, "calories"));
        }
    }

    private void deleteItem() {
        MenuItem selected = items.getSelectionModel().getSelectedItem();
        if (selected == null) {
            throw new IllegalArgumentException("Select an item to delete.");
        }
        if (drinks) {
            admin.deleteDrink(selected.getId());
        } else {
            admin.deleteFood(selected.getId());
        }
        clearFields();
    }

    private void perform(Runnable operation, String success) {
        try {
            operation.run();
            refresh();
            items.getSelectionModel().clearSelection();
            report.accept(success, true);
        } catch (IllegalArgumentException | IllegalStateException error) {
            report.accept(error.getMessage(), false);
        }
    }

    private void refresh() {
        List<MenuItem> menu = drinks ? admin.listDrinks() : admin.listFood();
        items.getItems().setAll(menu);
    }

    private void show(MenuItem item) {
        if (item == null) {
            return;
        }
        id.setText(String.valueOf(item.getId()));
        name.setText(item.getName());
        price.setText(item.getPrice().toPlainString());
        calories.setText(item.getCalories() == null ? "" : item.getCalories().toString());
    }

    private BigDecimal readPrice() {
        try {
            return new BigDecimal(price.getText().trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a number for the price, such as 12.50.");
        }
    }

    private static int readInteger(TextField field, String label) {
        try {
            return Integer.parseInt(field.getText().trim());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("Enter a whole number for " + label + ".");
        }
    }

    private void clearFields() {
        id.clear();
        name.clear();
        price.clear();
        calories.clear();
    }
}
