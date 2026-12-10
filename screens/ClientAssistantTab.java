// U2510245 - Egamov Muhammad
package screens;

import java.util.function.BiConsumer;

import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import server_client.Client;

final class ClientAssistantTab extends Tab {
    private final ShoppingCart cart;
    private final BiConsumer<String, Boolean> report;
    private final TextArea question = new TextArea();
    private final Label answer = new Label();
    private final Button ask = new Button("Ask Claude");

    ClientAssistantTab(ShoppingCart cart, BiConsumer<String, Boolean> report) {
        super("Ask Claude");
        this.cart = cart;
        this.report = report;
        setClosable(false);
        question.setPromptText("Ask a question about the menu.");
        question.setWrapText(true);
        question.setPrefRowCount(4);
        answer.setWrapText(true);
        answer.setText("The answer will appear here.");
        ask.setOnAction(event -> askQuestion());
        VBox content = new VBox(10, question, ask, answer);
        content.setPadding(new Insets(16));
        setContent(content);
    }

    private void askQuestion() {
        String prompt = question.getText().strip();
        if (prompt.isBlank()) {
            report.accept("Enter a question first.", false);
            return;
        }

        ask.setDisable(true);
        answer.setText("Waiting for a reply.");
        Task<String> request = new Task<>() {
            @Override
            protected String call() throws Exception {
                return new Client().askClaude(prompt, cart.orderItems());
            }
        };
        request.setOnSucceeded(event -> finish(request.getValue(), true));
        request.setOnFailed(event -> {
            Throwable error = request.getException();
            finish(error == null ? "The request failed." : error.getMessage(), false);
        });
        Thread worker = new Thread(request, "claude-request");
        worker.setDaemon(true);
        worker.start();
    }

    private void finish(String message, boolean success) {
        ask.setDisable(false);
        answer.setText(message == null ? "The request failed." : message);
        report.accept(success ? "Claude replied." : "Claude request failed.", success);
    }
}
