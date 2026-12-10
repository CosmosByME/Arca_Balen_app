// U2410015 - Abdusamatov Muslim
package server_client;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.List;

import db.RestaurantDatabase.OrderItem;

final class ClientProtocol {
    private ClientProtocol() {}

    static void validateCredentials(String username, String password) {
        if (username == null || username.isBlank() || username.length() > 50
                || username.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Username must be 1-50 characters with no spaces.");
        }
        if (password == null || password.isBlank() || password.length() > 100
                || password.indexOf('\n') >= 0 || password.indexOf('\r') >= 0) {
            throw new IllegalArgumentException("Password must be 1-100 characters.");
        }
    }

    static String serializeCart(List<OrderItem> items) {
        if (items.isEmpty()) {
            return "NONE";
        }
        StringBuilder result = new StringBuilder();
        for (OrderItem item : items) {
            if (item == null || item.type() == null || item.itemId() <= 0
                    || item.quantity() < 1 || item.quantity() > 20) {
                throw new IllegalArgumentException("The cart contains an invalid item or quantity.");
            }
            if (!result.isEmpty()) {
                result.append(';');
            }
            result.append(item.type().name()).append(',')
                    .append(item.itemId()).append(',').append(item.quantity());
        }
        return result.toString();
    }

    static String encode(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes(StandardCharsets.UTF_8));
    }

    static String decode(String encoded) throws IOException {
        try {
            return new String(Base64.getDecoder().decode(encoded), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException error) {
            throw new IOException("The server returned an invalid response.", error);
        }
    }
}
