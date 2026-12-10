// U2510245 - Egamov Muhammad
package screens;

import java.io.IOException;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import navigation.Navigator;
import server_client.Client;

public class RegisterScreen extends StackPane {
    public RegisterScreen() {
        Client client = new Client();

        Label title = new Label("Register");
        title.setFont(Font.font(24));

        TextField username = new TextField();
        username.setPromptText("Enter username");

        PasswordField password = new PasswordField();
        password.setPromptText("Enter password");

        PasswordField passwordAgain = new PasswordField();
        passwordAgain.setPromptText("Enter password again");

        Button registerAccountButton = new Button("Register");

        registerAccountButton.setMaxWidth(Double.MAX_VALUE);

        Label status = new Label();
        status.setWrapText(true);
        status.setStyle("-fx-text-fill: red;");

        registerAccountButton.setOnAction(event -> {
            String enteredUsername = username.getText().trim();
            String enteredPassword = password.getText();
            if (!enteredPassword.equals(passwordAgain.getText())) {
                status.setText("Passwords do not match.");
                return;
            }

            try {
                Client.RegistrationResult result = client.register(enteredUsername, enteredPassword);
                switch (result) {
                    case SUCCESS: {
                        Client.LoginSession session;
                        try {
                            session = client.loginWithSession(enteredUsername, enteredPassword);
                        } catch (IOException error) {
                            status.setText("Account created, but sign-in failed. Please log in.");
                            break;
                        }
                        if (session == null) {
                            status.setText("Account created. Please log in.");
                        } else {
                            Navigator.go("/client_page");
                        }
                        break;
                    }
                    case USERNAME_TAKEN:
                        status.setText("That username is already taken.");
                        break;
                    case INVALID_INPUT:
                        status.setText("Please enter a valid username and password.");
                        break;
                    default:
                        throw new IllegalStateException("Unknown registration result: " + result);
                }
            } catch (IllegalArgumentException exception) {
                status.setText(exception.getMessage());
            } catch (IOException exception) {
                status.setText("Could not connect to the authentication server.");
            }
        });

        Label registerLabel = new Label("Already have an account?");

        Button registerButton = new Button("Login");
        registerButton.setMaxWidth(Double.MAX_VALUE);

        registerButton.setOnAction(event -> {
            Navigator.go("/login");
        });

        VBox usernameGroup = new VBox(
            5, new Label("Username"), username
        );

        VBox passwordGroup = new VBox(
            5, new Label("Password"), password
        );

        VBox passwordAgainGroup = new VBox(
            5, new Label("Password again"), passwordAgain
        );

        VBox registerGroup = new VBox(
            5, registerLabel, registerButton
        );

        VBox form = new VBox(
            15, usernameGroup, passwordGroup, passwordAgainGroup, registerAccountButton, status, registerGroup
        );

        VBox content = new VBox(20, title, form);

        content.setAlignment(Pos.CENTER);
        content.setMaxWidth(300);

        setPadding(new Insets(20));
        setAlignment(Pos.CENTER);

        getChildren().add(content);
    }
    
}
