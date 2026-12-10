// U2510245 - Egamov Muhammad
package screens;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;

import db.RestaurantDatabase;
import db.RestaurantDatabase.MenuRow;
import db.RestaurantDatabase.MenuType;
import db.RestaurantDatabase.OrderReceipt;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

final class ClientShoppingTab extends Tab {
    private final RestaurantDatabase database;
    private final ShoppingCart cart;
    private final BiConsumer<String, Boolean> report;
    private final ListView<ShoppingCart.Product> menu = new ListView<>();
    private final ListView<ShoppingCart.Entry> cartView = new ListView<>();
    private final TextField quantity = new TextField("1");
    private final Label total = new Label();

    ClientShoppingTab(RestaurantDatabase database, ShoppingCart cart,
                      BiConsumer<String, Boolean> report) {
        super("Menu and cart");
        this.database = database;
        this.cart = cart;
        this.report = report;
        setClosable(false);
        menu.setPlaceholder(new Label("No menu items are available."));
        cartView.setPlaceholder(new Label("Your cart is empty."));
        quantity.setPromptText("Quantity");
        quantity.setPrefColumnCount(4);

        Button refresh = new Button("Refresh menu");
        refresh.setOnAction(event -> refreshMenu());
        Button add = new Button("Add to cart");
        add.setOnAction(event -> addSelected());
        Button remove = new Button("Remove selected");
        remove.setOnAction(event -> removeSelected());
        Button clear = new Button("Clear cart");
        clear.setOnAction(event -> clearCart());
        Button checkout = new Button("Place order");
        checkout.setOnAction(event -> placeOrder());

        VBox content = new VBox(10, new Label("Food and drinks"), menu,
                new HBox(8, new Label("Quantity"), quantity, add, refresh),
                new Label("Your cart"), cartView, new HBox(8, remove, clear, total, checkout));
        content.setPadding(new Insets(16));
        setContent(content);
        refreshMenu();
    }

    private void refreshMenu() {
        try {
            List<ShoppingCart.Product> products = new ArrayList<>();
            addProducts(products, MenuType.FOOD);
            addProducts(products, MenuType.DRINK);
            cart.refreshProducts(products);
            menu.getItems().setAll(products);
            refreshCart();
            report.accept("Menu refreshed.", true);
        } catch (IllegalStateException error) {
            report.accept(error.getMessage(), false);
        }
    }

    private void addProducts(List<ShoppingCart.Product> products, MenuType type) {
        for (MenuRow row : database.listMenu(type)) {
            products.add(new ShoppingCart.Product(type, row.id, row.name, row.price, row.calories));
        }
    }

    private void addSelected() {
        ShoppingCart.Product selected = menu.getSelectionModel().getSelectedItem();
        if (selected == null) {
            report.accept("Select a menu item first.", false);
            return;
        }
        try {
            cart.add(selected, Integer.parseInt(quantity.getText().trim()));
            refreshCart();
            report.accept(selected.name() + " added to your cart.", true);
        } catch (NumberFormatException error) {
            report.accept("Enter a whole number for quantity.", false);
        } catch (IllegalArgumentException error) {
            report.accept(error.getMessage(), false);
        }
    }

    private void removeSelected() {
        ShoppingCart.Entry selected = cartView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            report.accept("Select a cart item to remove.", false);
            return;
        }
        cart.remove(selected);
        refreshCart();
        report.accept("Item removed from your cart.", true);
    }

    private void clearCart() {
        cart.clear();
        refreshCart();
        report.accept("Cart cleared.", true);
    }

    private void placeOrder() {
        try {
            OrderReceipt receipt = database.placeOrder(cart.orderItems());
            cart.clear();
            refreshCart();
            report.accept("Order #" + receipt.orderId() + " placed. Total: "
                    + receipt.total().toPlainString(), true);
        } catch (IllegalArgumentException | IllegalStateException error) {
            report.accept(error.getMessage(), false);
        }
    }

    private void refreshCart() {
        cartView.getItems().setAll(cart.entries());
        total.setText("Total: " + cart.total().toPlainString());
    }
}
