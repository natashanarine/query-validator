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

// main window - type a query, hit execute/enter, results show below.
// JavaFX creates the window and calls start() to build it.
public class App extends Application {

    // does the validating + running; this class only handles the UI
    private final DatabaseService databaseService = new DatabaseService();

    private TextField queryField;
    private Button executeButton;
    private TextArea resultsArea;

    @Override
    public void start(Stage stage) {
        // header
        Label title = new Label("✿ SQL Query Helper ✿");
        title.getStyleClass().add("title");
        Label subtitle = new Label("SELECT, UPDATE or DELETE  ·  connected to " + DbConfig.DATABASE);
        subtitle.getStyleClass().add("subtitle");
        VBox header = new VBox(2, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 14, 0));

        // query input
        Label inputLabel = new Label("SQL Query Input");
        inputLabel.getStyleClass().add("section-label");

        queryField = new TextField();
        queryField.setPromptText("Example: SELECT * FROM flights");
        queryField.setOnAction(event -> runQuery());   // enter key runs it too
        HBox.setHgrow(queryField, Priority.ALWAYS);    // field stretches to fill the row

        executeButton = new Button("Execute");
        executeButton.getStyleClass().add("execute-button");
        executeButton.setOnAction(event -> runQuery());

        // field and button side by side, label above them
        HBox inputRow = new HBox(10, queryField, executeButton);
        inputRow.setAlignment(Pos.CENTER_LEFT);

        VBox inputCard = new VBox(8, inputLabel, inputRow);
        inputCard.getStyleClass().add("card");

        VBox top = new VBox(header, inputCard);
        top.setPadding(new Insets(0, 0, 14, 0));

        // results
        Label resultsLabel = new Label("Query Results");
        resultsLabel.getStyleClass().add("section-label");

        resultsArea = new TextArea();
        resultsArea.setEditable(false);
        // monospaced so the text table from ResultFormatter lines up in columns
        resultsArea.setFont(Font.font("Monospaced", 13));
        resultsArea.setPromptText("Results and error messages appear here.");
        VBox.setVgrow(resultsArea, Priority.ALWAYS);   // results box grows with the window

        VBox center = new VBox(8, resultsLabel, resultsArea);
        center.getStyleClass().add("card");

        Label footer = new Label("tip: press Enter to run your query");
        footer.getStyleClass().add("footer");
        BorderPane.setAlignment(footer, Pos.CENTER);
        BorderPane.setMargin(footer, new Insets(10, 0, 0, 0));

        // header + input on top, results take the rest of the space
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18, 20, 14, 20));
        root.setTop(top);
        root.setCenter(center);
        root.setBottom(footer);

        Scene scene = new Scene(root, 900, 640);
        // colors, rounded corners etc. live in src/main/resources/com/example/queryui/styles.css
        scene.getStylesheets().add(App.class.getResource("styles.css").toExternalForm());

        stage.setTitle("JavaFX Database Query UI");
        stage.setScene(scene);
        stage.setMinWidth(600);
        stage.setMinHeight(400);
        stage.show();
        queryField.requestFocus();
    }

    // run on a background thread so the UI doesn't freeze.
    // talking to Azure can take a second or more; doing it on the UI thread would lock up the window.
    private void runQuery() {
        if (executeButton.isDisabled()) {
            return; // already running
        }

        // read the text on the UI thread before handing it to the background thread
        String sql = queryField.getText();
        setBusy(true);
        resultsArea.getStyleClass().remove("error");
        resultsArea.setText("Running query...");

        // call() runs on the background thread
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
        // "error" style class tints the results box red-pink (see styles.css)
        task.setOnFailed(event -> {
            resultsArea.getStyleClass().add("error");
            resultsArea.setText(describeError(task.getException()));
            setBusy(false);
        });

        Thread worker = new Thread(task, "query-worker");
        // daemon = closing the window doesn't wait for a running query to finish
        worker.setDaemon(true);
        worker.start();
    }

    // disable the button while a query runs so it can't be started twice
    private void setBusy(boolean busy) {
        executeButton.setDisable(busy);
        executeButton.setText(busy ? "Running..." : "Execute");
    }

    // readable error text for the results box
    private String describeError(Throwable error) {
        // rejected by QueryValidator - never reached the database
        if (error instanceof IllegalArgumentException) {
            return "Validation error: " + error.getMessage();
        }
        // the database or connection failed (bad table name, syntax error, wrong password...)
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
