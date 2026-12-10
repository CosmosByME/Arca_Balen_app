// U2410015 - Abdusamatov Muslim
package server_client;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.sql.SQLException;

public final class Server {
    private static final int PORT = 8000;

    private Server() {}

    public static void main(String[] args) {
        AuthenticationService authentication = new AuthenticationService();
        try {
            authentication.initialize();
        } catch (SQLException error) {
            System.err.println("Could not initialize the database: " + error.getMessage());
            return;
        }

        ClaudeRequestHandler claude = new ClaudeRequestHandler();
        try (ServerSocket server = new ServerSocket(PORT, 50, InetAddress.getByName("127.0.0.1"))) {
            System.out.println("Server started on port " + PORT + ".");
            while (true) {
                Socket client = server.accept();
                Thread worker = new Thread(
                        () -> new ClientHandler(authentication, claude).handle(client),
                        "client-" + client.getPort());
                worker.start();
            }
        } catch (IOException error) {
            System.err.println("Server error: " + error.getMessage());
        }
    }
}
