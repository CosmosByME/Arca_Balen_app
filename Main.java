// U2510245 - Egamov Muhammad
import javafx.application.Application;
import javafx.stage.Stage;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;

import navigation.Navigator;
import screens.AdminPage;
import screens.ClientPage;
import screens.LoginScreen;
import screens.RegisterScreen;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        Scene scene = new Scene(new StackPane(), 800, 600);

        Navigator.init(scene);

        Navigator.register("/login", LoginScreen::new);
        Navigator.register("/register", RegisterScreen::new);
        Navigator.register("/admin_page", AdminPage::new);
        Navigator.register("/client_page", ClientPage::new);

        Navigator.go("/login");

        stage.setTitle("Arca Balen");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}