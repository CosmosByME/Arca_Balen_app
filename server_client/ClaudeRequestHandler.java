// U2410015 - Abdusamatov Muslim
package server_client;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

import assistant.ClaudeService;
import assistant.RestaurantContextProvider;
import db.RestaurantDatabase;
import db.RestaurantDatabase.MenuType;
import db.RestaurantDatabase.OrderItem;

final class ClaudeRequestHandler {
    private final ClaudeService claude = new ClaudeService();
    private final RestaurantContextProvider context =
            new RestaurantContextProvider(new RestaurantDatabase());

    void handle(String request, PrintWriter output) {
        String[] parts = request.split(" ", 4);
        if (parts.length != 4) {
            sendError(output, "Invalid Claude request.");
            return;
        }
        SessionStore.Session session = SessionStore.find(parts[1]);
        if (session == null || !"CLIENT".equals(session.role())) {
            sendError(output, "Your client session is invalid or expired. Please log in again.");
            return;
        }
        try {
            if (parts[2].length() > 8_000 || parts[3].length() > 8_000) {
                throw new IllegalArgumentException("Question must be between 1 and 2000 characters.");
            }
            String question = decode(parts[2]);
            String cart = decode(parts[3]);
            String answer = claude.ask(question, context.createContext(decodeCart(cart)));
            output.println("CLAUDE_OK " + encode(answer));
        } catch (IllegalArgumentException | IllegalStateException | IOException error) {
            sendError(output, error.getMessage());
        }
    }

    private static List<OrderItem> decodeCart(String cart) {
        if ("NONE".equals(cart)) {
            return List.of();
        }
        String[] entries = cart.split(";", -1);
        if (entries.length > 50) {
            throw new IllegalArgumentException("The cart contains too many items.");
        }
        List<OrderItem> items = new ArrayList<>();
        for (String entry : entries) {
            String[] fields = entry.split(",", -1);
            if (fields.length != 3) {
                throw new IllegalArgumentException("The cart contains an invalid item.");
            }
            try {
                items.add(new OrderItem(MenuType.valueOf(fields[0]),
                        Integer.parseInt(fields[1]), Integer.parseInt(fields[2])));
            } catch (IllegalArgumentException error) {
                throw new IllegalArgumentException("The cart contains an invalid item.", error);
            }
        }
        return items;
    }

    private static String decode(String value) {
        return new String(Base64.getDecoder().decode(value), StandardCharsets.UTF_8);
    }

    private static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    private static void sendError(PrintWriter output, String message) {
        String safeMessage = message == null || message.isBlank() ? "Claude request failed." : message;
        output.println("CLAUDE_ERROR " + encode(safeMessage));
    }
}
