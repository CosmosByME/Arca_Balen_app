// U2410015 - Abdusamatov Muslim
package server_client;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.List;

import db.RestaurantDatabase.OrderItem;

public final class Client {
    private static final String HOST = "127.0.0.1";
    private static final int PORT = 8000;
    private static volatile String currentSessionToken;

    public enum Role {
        ADMIN,
        CLIENT
    }

    public record LoginSession(Role role, String token) {}

    public enum RegistrationResult {
        SUCCESS,
        USERNAME_TAKEN,
        INVALID_INPUT
    }

    public Role login(String username, String password) throws IOException {
        LoginSession session = loginWithSession(username, password);
        return session == null ? null : session.role();
    }

    public LoginSession loginWithSession(String username, String password) throws IOException {
        ClientProtocol.validateCredentials(username, password);
        currentSessionToken = null;
        String response = sendRequest("LOGIN " + username + " " + password);
        if ("LOGIN_FAIL".equals(response)) {
            currentSessionToken = null;
            return null;
        }
        String[] parts = response.split(" ", 3);
        if (parts.length == 3 && "LOGIN_OK".equals(parts[0])) {
            Role role;
            try {
                role = Role.valueOf(parts[1]);
            } catch (IllegalArgumentException error) {
                throw new IOException("Unexpected login response from server.", error);
            }
            if (parts[2].isBlank()) {
                throw new IOException("The authentication server did not issue a session.");
            }
            currentSessionToken = parts[2];
            return new LoginSession(role, parts[2]);
        }
        throw new IOException("Unexpected login response from server.");
    }

    public String askClaude(String question, List<OrderItem> cartItems) throws IOException {
        if (question == null || question.isBlank() || question.length() > 2_000) {
            throw new IllegalArgumentException("Question must be between 1 and 2000 characters.");
        }
        if (cartItems == null || cartItems.size() > 50) {
            throw new IllegalArgumentException("The cart contains too many items.");
        }
        String token = currentSessionToken;
        if (token == null) {
            throw new IOException("Please log in again before asking Claude.");
        }
        String encodedQuestion = ClientProtocol.encode(question);
        String encodedCart = ClientProtocol.encode(ClientProtocol.serializeCart(cartItems));
        String response = sendRequest(
                "ASK_CLAUDE " + token + " " + encodedQuestion + " " + encodedCart, 65_000);
        if (response.startsWith("CLAUDE_OK ")) {
            return ClientProtocol.decode(response.substring("CLAUDE_OK ".length()));
        }
        if (response.startsWith("CLAUDE_ERROR ")) {
            throw new IOException(ClientProtocol.decode(response.substring("CLAUDE_ERROR ".length())));
        }
        throw new IOException("Unexpected Claude response from server.");
    }

    public void logout() throws IOException {
        String token = currentSessionToken;
        currentSessionToken = null;
        if (token == null) {
            return;
        }
        String response = sendRequest("LOGOUT " + token);
        if (!"LOGOUT_OK".equals(response) && !"LOGOUT_EXPIRED".equals(response)) {
            throw new IOException("Unexpected logout response from server.");
        }
    }

    public RegistrationResult register(String username, String password) throws IOException {
        ClientProtocol.validateCredentials(username, password);
        String response = sendRequest("REGISTER " + username + " " + password);
        switch (response) {
            case "REGISTER_OK":
                return RegistrationResult.SUCCESS;
            case "REGISTER_EXISTS":
                return RegistrationResult.USERNAME_TAKEN;
            case "REGISTER_INVALID":
                return RegistrationResult.INVALID_INPUT;
            default:
                throw new IOException("Unexpected registration response from server.");
        }
    }

    private static String sendRequest(String request) throws IOException {
        return sendRequest(request, 5_000);
    }

    private static String sendRequest(String request, int timeoutMillis) throws IOException {
        try (Socket socket = new Socket(HOST, PORT)) {
            socket.setSoTimeout(timeoutMillis);
            try (BufferedReader in = new BufferedReader(
                         new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
                 BufferedWriter out = new BufferedWriter(
                         new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8))) {
                if (in.readLine() == null) {
                    throw new IOException("Server closed the connection.");
                }
                out.write(request);
                out.newLine();
                out.flush();

                String response = in.readLine();
                if (response == null) {
                    throw new IOException("Server closed the connection before responding.");
                }
                return response;
            }
        }
    }
}
