package com.amhara;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import com.amhara.grammar.Yylex;
import com.amhara.grammar.parser;
import com.amhara.node.ProgramNode;
import com.amhara.node.RunEnv;
import java.io.*;
import java.nio.charset.StandardCharsets;

public class App extends Application {

    private TextArea codeInput;
    private TextArea consoleOutput;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Amhara Language IDE");

        codeInput = new TextArea();
        codeInput.setPromptText("Enter Amhara code here...");
        codeInput.setPrefHeight(400);

        Button runButton = new Button("Run Program");
        runButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white;");
        runButton.setOnAction(e -> runInterpreter());

        consoleOutput = new TextArea();
        consoleOutput.setEditable(false);
        consoleOutput.setPromptText("Output will appear here...");
        consoleOutput.setStyle("-fx-control-inner-background: #000000; -fx-text-fill: #00FF00;");

        VBox root = new VBox(10, new Label("Amhara Code:"), codeInput, runButton, new Label("Console:"), consoleOutput);
        root.setPadding(new Insets(15));

        Scene scene = new Scene(root, 800, 700);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void runInterpreter() {
        consoleOutput.clear();
        consoleOutput.setStyle("-fx-control-inner-background: #000000; -fx-text-fill: #00FF00;");
        String sourceCode = codeInput.getText();

        PrintStream originalOut = System.out;
        PrintStream originalErr = System.err;
        ByteArrayOutputStream stdoutBuffer = new ByteArrayOutputStream();
        ByteArrayOutputStream stderrBuffer = new ByteArrayOutputStream();
        PrintStream capturedOut = new PrintStream(stdoutBuffer, true, StandardCharsets.UTF_8);
        PrintStream capturedErr = new PrintStream(stderrBuffer, true, StandardCharsets.UTF_8);

        System.setOut(capturedOut);
        System.setErr(capturedErr);

        try {
            StringReader reader = new StringReader(sourceCode);
            Yylex lexer = new Yylex(reader);
            parser p = new parser(lexer);

            Object parseResult = p.parse().value;
            ProgramNode root = (ProgramNode) parseResult;

            if (root == null) {
                throw new IllegalStateException("Parsing failed. See diagnostics below.");
            }

            root.eval(new RunEnv());

            String stdoutText = stdoutBuffer.toString(StandardCharsets.UTF_8);
            String stderrText = stderrBuffer.toString(StandardCharsets.UTF_8);

            if (!stdoutText.isBlank()) {
                consoleOutput.appendText(stdoutText);
            }
            if (!stderrText.isBlank()) {
                consoleOutput.setStyle("-fx-control-inner-background: #000000; -fx-text-fill: #FF0000;");
                consoleOutput.appendText("\nDiagnostics:\n" + stderrText);
                consoleOutput.appendText("\n--- Execution Finished With Parser/Lexer Errors ---");
            } else {
                consoleOutput.appendText("\n--- Execution Finished Successfully ---");
            }

        } catch (Exception e) {
            consoleOutput.setStyle("-fx-control-inner-background: #000000; -fx-text-fill: #FF0000;");
            consoleOutput.appendText("Error: " + e.getMessage() + "\n");
            if (e.getCause() != null) {
                consoleOutput.appendText("Cause: " + e.getCause().getMessage() + "\n");
            }

            String stderrText = stderrBuffer.toString(StandardCharsets.UTF_8);
            if (!stderrText.isBlank()) {
                consoleOutput.appendText("\nDiagnostics:\n" + stderrText);
            }
        } finally {
            System.setOut(originalOut);
            System.setErr(originalErr);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
