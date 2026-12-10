// U2510245 - Egamov Muhammad
package screens;

import java.io.IOException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import navigation.Navigator;
import server_client.Client;

public class LoginScreen extends StackPane {

    public LoginScreen() {
        Client client = new Client();

        Label title = new Label("Login");
        title.setFont(Font.font(24));

        TextField username = new TextField();
        username.setPromptText("Enter username");

        PasswordField password = new PasswordField();
        password.setPromptText("Enter password");

        Button loginButton = new Button("Login");
        loginButton.setMaxWidth(Double.MAX_VALUE);

        Label status = new Label();
        status.setWrapText(true);
        status.setStyle("-fx-text-fill: red;");

        loginButton.setOnAction(event -> {
            String enteredUsername = username.getText().trim();
            String enteredPassword = password.getText();
            try {
                Client.LoginSession session = client.loginWithSession(enteredUsername, enteredPassword);
                if (session == null) {
                    status.setText("Incorrect username or password.");
                    password.clear();
                } else {
                    Navigator.go(session.role() == Client.Role.ADMIN ? "/admin_page" : "/client_page");
                }
            } catch (IllegalArgumentException exception) {
                status.setText(exception.getMessage());
            } catch (IOException exception) {
                status.setText("Could not connect to the authentication server.");
            }
        });

        Label registerLabel = new Label("Don't have an account?");

        Button registerButton = new Button("Create Account");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setOnAction(event -> {
            Navigator.go("/register");
        });

        VBox usernameGroup = new VBox(
            5, new Label("Username"), username
        );

        VBox passwordGroup = new VBox(
            5, new Label("Password"), password
        );
        VBox registerGroup = new VBox(
            5, registerLabel, registerButton
        );

        VBox form = new VBox(
            15, usernameGroup, passwordGroup, loginButton, status, registerGroup
        );

        VBox content = new VBox(20, title, form);

        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(300);
        content.setMaxHeight(Region.USE_PREF_SIZE);

        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        getChildren().add(content);
    }
}