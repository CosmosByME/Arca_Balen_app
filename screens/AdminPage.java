// U2510245 - Egamov Muhammad
package screens;

import java.io.IOException;
import java.sql.SQLException;

import admin.Admin;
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

public final class AdminPage extends BorderPane {
    private final TabPane sections = new TabPane();
    private final Label status = new Label();

    public AdminPage() {
        status.setWrapText(true);
        setTop(createHeader());
        setCenter(sections);
        setBottom(status);
        BorderPane.setMargin(sections, new Insets(0, 24, 16, 24));
        BorderPane.setMargin(status, new Insets(0, 24, 16, 24));

        try {
            RestaurantDatabase database = new RestaurantDatabase();
            database.initialize();
            Admin admin = new Admin(database);
            sections.getTabs().setAll(
                    new AdminPeopleTab("Admins", admin, false, this::setStatus),
                    new AdminPeopleTab("Customers", admin, true, this::setStatus),
                    new AdminMenuTab("Food", admin, false, this::setStatus),
                    new AdminMenuTab("Drinks", admin, true, this::setStatus));
            sections.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
            setStatus("Connected to the restaurant database.", true);
        } catch (SQLException | IllegalStateException error) {
            sections.setDisable(true);
            setStatus("Could not load the restaurant database: " + error.getMessage(), false);
        }
    }

    private HBox createHeader() {
        Label title = new Label("Restaurant administration");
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
