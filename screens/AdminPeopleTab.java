// U2510245 - Egamov Muhammad
package screens;

import java.util.Map;
import java.util.function.BiConsumer;

import admin.Admin;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

final class AdminPeopleTab extends Tab {
    private final Admin admin;
    private final boolean customers;
    private final BiConsumer<String, Boolean> report;
    private final ListView<Person> people = new ListView<>();
    private final TextField name = new TextField();

    AdminPeopleTab(String title, Admin admin, boolean customers, BiConsumer<String, Boolean> report) {
        super(title);
        this.admin = admin;
        this.customers = customers;
        this.report = report;
        setClosable(false);
        people.setPlaceholder(new Label("No " + title.toLowerCase() + " yet."));
        people.getSelectionModel().selectedItemProperty().addListener((observable, old, selected) -> {
            if (selected != null) {
                name.setText(selected.name());
            }
        });

        VBox content = new VBox(10, people);
        if (customers) {
            name.setPromptText("Customer name");
            Button update = new Button("Update name");
            update.setOnAction(event -> updateSelected());
            Button delete = new Button("Delete selected");
            delete.setOnAction(event -> deleteSelected());
            content.getChildren().addAll(name, new HBox(8, update, delete));
        }
        content.setPadding(new javafx.geometry.Insets(16));
        setContent(content);
        refresh();
    }

    private void updateSelected() {
        Person selected = people.getSelectionModel().getSelectedItem();
        if (selected == null) {
            report.accept("Select a customer first.", false);
            return;
        }
        perform(() -> admin.updateCustomer(selected.id(), name.getText()), "Customer updated.");
    }

    private void deleteSelected() {
        Person selected = people.getSelectionModel().getSelectedItem();
        if (selected == null) {
            report.accept("Select a customer first.", false);
            return;
        }
        perform(() -> admin.deleteCustomer(selected.id()), "Customer deleted.");
        name.clear();
    }

    private void perform(Runnable action, String success) {
        try {
            action.run();
            refresh();
            people.getSelectionModel().clearSelection();
            report.accept(success, true);
        } catch (IllegalArgumentException | IllegalStateException error) {
            report.accept(error.getMessage(), false);
        }
    }

    private void refresh() {
        Map<Integer, String> rows = customers ? admin.listCustomers() : admin.listAdmins();
        people.getItems().setAll(rows.entrySet().stream()
                .map(entry -> new Person(entry.getKey(), entry.getValue()))
                .toList());
    }

    private record Person(int id, String name) {
        @Override
        public String toString() {
            return id + " - " + name;
        }
    }
}
