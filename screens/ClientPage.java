// U2510245 - Egamov Muhammad
package screens;

import java.io.IOException;
import java.sql.SQLException;

import db.RestaurantDatabase;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TabPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import navigation.Navigator;
import server_client.Client;

public final class ClientPage extends BorderPane {
    private final TabPane sections = new TabPane();
    private final Label status = new Label();

    public ClientPage() {
        status.setWrapText(true);
        setTop(createHeader());
        setCenter(sections);
        setBottom(status);
        BorderPane.setMargin(sections, new Insets(0, 24, 16, 24));
        BorderPane.setMargin(status, new Insets(0, 24, 16, 24));

        try {
            RestaurantDatabase database = new RestaurantDatabase();
            database.initialize();
            ShoppingCart cart = new ShoppingCart();
            sections.getTabs().setAll(
                    new ClientShoppingTab(database, cart, this::setStatus),
                    new ClientAssistantTab(cart, this::setStatus));
            sections.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            setStatus("Choose food and drinks, then add them to your cart.", true);
        } catch (SQLException | IllegalStateException error) {
            sections.setDisable(true);
            setStatus("Could not load the restaurant menu: " + error.getMessage(), false);
        }
    }

    private HBox createHeader() {
        Label title = new Label("Arca Balen");
        Button logout = new Button("Log out");
        logout.setOnAction(event -> {
            try {
                new Client().logout();
            } catch (IOException error) {
                setStatus("Could not end the server session: " + error.getMessage(), false);
            }
            Navigator.go("/login");
        });

        HBox header = new HBox(title, spacer(), logout);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setPadding(new Insets(24));
        return header;
    }

    private void setStatus(String message, boolean success) {
        status.setText(message);
        status.setStyle(success ? "-fx-text-fill: #067647;" : "-fx-text-fill: #b42318;");
    }

    private static Region spacer() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        return region;
    }
}
