package com.mycompany.memoryallocationjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;

public class MemoryAllocationJava extends Application {
    MemoryManager manager;
    TextArea outputArea;
    @Override
    public void start(Stage stage) {

        Label memoryLabel = new Label("Total Memory Size:");

        TextField memoryField = new TextField();

        Button createMemoryButton = new Button("Create Memory");

        TextField holeStartField = new TextField();
        holeStartField.setPromptText("Hole Start");

        TextField holeSizeField = new TextField();
        holeSizeField.setPromptText("Hole Size");

        Button addHoleButton = new Button("Add Hole");
        
        outputArea = new TextArea();
        outputArea.setPrefHeight(400);

        createMemoryButton.setOnAction(e -> {
            int size = Integer.parseInt(memoryField.getText());
            manager = new MemoryManager(size);
            outputArea.appendText("Memory Created: " + size + "\n");
        });

        addHoleButton.setOnAction(e -> {
            int start = Integer.parseInt(holeStartField.getText());
            int size = Integer.parseInt(holeSizeField.getText());
            manager.addHole(start, size);
            outputArea.appendText(
                    "Hole Added -> Start: "
                    + start +
                    " Size: "
                    + size +
                    "\n"
            );

            holeStartField.clear();
            holeSizeField.clear();
        });

        HBox memoryBox = new HBox(10,
                memoryLabel,
                memoryField,
                createMemoryButton);
        HBox holeBox = new HBox(10,
                holeStartField,
                holeSizeField,
                addHoleButton);
        VBox root = new VBox(15,
                memoryBox,
                holeBox,
                outputArea);
        root.setPadding(new Insets(20));
        Scene scene = new Scene(root, 800, 600);
        stage.setTitle("Memory Allocation Project");
        stage.setScene(scene);
        stage.show();
    }
    public static void main(String[] args) {
        launch();
    }
}
