// U2510245 - Egamov Muhammad
package navigation;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import javafx.scene.Parent;
import javafx.scene.Scene;

public class Navigator {
    private static Scene scene;

    private static final Map<String, Supplier<Parent>> routes = new HashMap<>();

    private static final Deque<Parent> history = new ArrayDeque<>();

    public static void init(Scene mainScene) {
        Navigator.scene = mainScene;
    }

    public static void register(String route, Supplier<Parent> screenSupplier) {
        routes.put(route, screenSupplier);
    }

    private static Parent createScreen(String route) {
        if(!routes.containsKey(route)) {
            throw new IllegalArgumentException("Route not found: " + route);
        } 

        return routes.get(route).get();
    }

    public static void go(String route) {
        Parent screen = createScreen(route);

        history.clear();
        history.push(screen);
        scene.setRoot(screen);
    }

    public static void push(String route) {
        Parent screen = createScreen(route);

        history.push(screen);
        scene.setRoot(screen);
    }

    public static void pop() {
        if(canPop()) {
            history.pop();
            scene.setRoot(history.peek());
        }
    }

    public static boolean canPop() {
        return history.size() > 1;
    }
}
