// U2410015 - Abdusamatov Muslim
package server_client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

final class ClientHandler {
    private final AuthenticationService authentication;
    private final ClaudeRequestHandler claude;

    ClientHandler(AuthenticationService authentication, ClaudeRequestHandler claude) {
        this.authentication = authentication;
        this.claude = claude;
    }

    void handle(Socket client) {
        String username = client.getInetAddress() + ":" + client.getPort();
        try (client;
             BufferedReader input = new BufferedReader(
                     new InputStreamReader(client.getInputStream(), StandardCharsets.UTF_8));
             PrintWriter output = new PrintWriter(client.getOutputStream(), true, StandardCharsets.UTF_8)) {
            output.println("Welcome! You are connected to the server.");
            String request;
            while ((request = input.readLine()) != null) {
                if (request.startsWith("LOGIN ")) {
                    username = login(request, output, username);
                } else if (request.startsWith("REGISTER ")) {
                    register(request, output);
                } else if (request.startsWith("ASK_CLAUDE ")) {
                    claude.handle(request, output);
                } else if (request.startsWith("LOGOUT ")) {
                    output.println(SessionStore.remove(request.substring(7))
                            ? "LOGOUT_OK" : "LOGOUT_EXPIRED");
                } else if (request.equalsIgnoreCase("exit")) {
                    output.println("Goodbye!");
                    break;
                } else {
                    authentication.saveMessage(username, request);
                    output.println("Server received: " + request);
                }
            }
        } catch (IOException | SQLException error) {
            System.err.println("Problem with client " + username + ": " + error.getMessage());
        }
    }

    private String login(String request, PrintWriter output, String currentUsername) throws SQLException {
        String[] parts = request.split(" ", 3);
        String role = parts.length == 3 ? authentication.login(parts[1], parts[2]) : null;
        if (role == null) {
            output.println("LOGIN_FAIL");
            return currentUsername;
        }
        output.println("LOGIN_OK " + role + " " + SessionStore.create(parts[1], role));
        return parts[1];
    }

    private void register(String request, PrintWriter output) throws SQLException {
        String[] parts = request.split(" ", 3);
        if (parts.length != 3 || !AuthenticationService.validCredentials(parts[1], parts[2])) {
            output.println("REGISTER_INVALID");
        } else {
            output.println(authentication.register(parts[1], parts[2])
                    ? "REGISTER_OK" : "REGISTER_EXISTS");
        }
    }
}
