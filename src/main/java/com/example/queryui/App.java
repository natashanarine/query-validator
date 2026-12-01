package com.example.queryui;

import java.sql.SQLException;

import javafx.application.Application;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;

// main window - type a query, hit execute/enter, results show below
public class App extends Application {

    private final DatabaseService databaseService = new DatabaseService();

    private TextField queryField;
    private Button executeButton;
    private TextArea resultsArea;

    @Override
    public void start(Stage stage) {
        // query input
        Label inputLabel = new Label("SQL Query Input");
        inputLabel.setStyle("-fx-font-weight: bold;");

        queryField = new TextField();
        queryField.setPromptText("Example: SELECT * FROM dbo.Students");
        queryField.setOnAction(event -> runQuery());   // enter key runs it too
        HBox.setHgrow(queryField, Priority.ALWAYS);

        executeButton = new Button("Execute");
        executeButton.setOnAction(event -> runQuery());

        HBox inputRow = new HBox(10, queryField, executeButton);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        VBox top = new VBox(6, inputLabel, inputRow);
        top.setPadding(new Insets(0, 0, 12, 0));

        // results
        Label resultsLabel = new Label("Query Results");
        resultsLabel.setStyle("-fx-font-weight: bold;");

        resultsArea = new TextArea();
        resultsArea.setEditable(false);
        resultsArea.setFont(Font.font("Monospaced", 13));
        resultsArea.setPromptText("Results and error messages appear here.");
        VBox.setVgrow(resultsArea, Priority.ALWAYS);

        VBox center = new VBox(6, resultsLabel, resultsArea);

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(12));
        root.setTop(top);
        root.setCenter(center);

        stage.setTitle("JavaFX Database Query UI");
        stage.setScene(new Scene(root, 900, 600));
        stage.setMinWidth(600);
        stage.setMinHeight(400);
        stage.show();
        queryField.requestFocus();
    }

    // run on a background thread so the UI doesn't freeze
    private void runQuery() {
        if (executeButton.isDisabled()) {
            return; // already running
        }

        String sql = queryField.getText();
        setBusy(true);
        resultsArea.setText("Running query...");

        Task<String> task = new Task<>() {
            @Override
            protected String call() throws Exception {
                return databaseService.execute(sql);
            }
        };

        // these run on the fx thread so updating the UI is fine
        task.setOnSucceeded(event -> {
            resultsArea.setText(task.getValue());
            setBusy(false);
        });
        task.setOnFailed(event -> {
            resultsArea.setText(describeError(task.getException()));
            setBusy(false);
        });

        Thread worker = new Thread(task, "query-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void setBusy(boolean busy) {
        executeButton.setDisable(busy);
        executeButton.setText(busy ? "Running..." : "Execute");
    }

    // readable error text for the results box
    private String describeError(Throwable error) {
        if (error instanceof IllegalArgumentException) {
            return "Validation error: " + error.getMessage();
        }
        if (error instanceof SQLException sqlError) {
            return "Database error (SQLState " + sqlError.getSQLState()
                    + ", error code " + sqlError.getErrorCode() + "):\n"
                    + sqlError.getMessage();
        }
        return "Unexpected error: " + error;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
