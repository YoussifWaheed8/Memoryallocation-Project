package com.mycompany.memoryallocationjava;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import java.util.ArrayList;

public class App extends Application {

    MemoryManager manager;
    Process currentProcess;
    int expectedSegments = 0, addedSegments = 0;
    TextArea outputArea, segmentTableArea;
    VBox memoryView;

    @Override
    public void start(Stage stage) {

        TextField memoryField = new TextField();
        memoryField.setPromptText("Total Memory Size");

        TextField holeStartField = new TextField();
        holeStartField.setPromptText("Hole Start");

        TextField holeSizeField = new TextField();
        holeSizeField.setPromptText("Hole Size");

        TextField processNameField = new TextField();
        processNameField.setPromptText("Process Name");

        TextField numberOfSegmentsField = new TextField();
        numberOfSegmentsField.setPromptText("Number of Segments");

        TextField segmentNameField = new TextField();
        segmentNameField.setPromptText("Segment Name");

        TextField segmentSizeField = new TextField();
        segmentSizeField.setPromptText("Segment Size");

        TextField deallocateField = new TextField();
        deallocateField.setPromptText("Process To Deallocate");

        Button createMemoryButton = new Button("Create Memory");
        Button addHoleButton = new Button("Add Hole");
        Button createProcessButton = new Button("Create Process");
        Button addSegmentButton = new Button("Add Segment");
        Button allocateButton = new Button("Allocate Process");
        Button deallocateButton = new Button("Deallocate");

        ComboBox<String> methodBox = new ComboBox<>();
        methodBox.getItems().addAll("First Fit", "Best Fit");
        methodBox.setPromptText("Allocation Method");
        
        outputArea = new TextArea();
        outputArea.setPrefHeight(300);
        outputArea.setPrefWidth(500);
        outputArea.setEditable(false);
        segmentTableArea = new TextArea();
        segmentTableArea.setPrefHeight(250);
        segmentTableArea.setEditable(false);
        memoryView = new VBox(2);
        memoryView.setPrefWidth(380);
        memoryView.setPadding(new Insets(10));
        memoryView.setStyle("-fx-border-color:black;-fx-background-color:white;");

        createMemoryButton.setOnAction(e -> {
            manager = new MemoryManager(Integer.parseInt(memoryField.getText()));
            outputArea.appendText("Memory Created\n");
            drawMemory();
            updateSegmentTable();
        });

        addHoleButton.setOnAction(e -> {
            manager.addHole(Integer.parseInt(holeStartField.getText()), Integer.parseInt(holeSizeField.getText()));
            outputArea.appendText("Hole Added\n");
            holeStartField.clear();
            holeSizeField.clear();
            drawMemory();
            updateSegmentTable();
        });

        createProcessButton.setOnAction(e -> {
            currentProcess = new Process(processNameField.getText());
            expectedSegments = Integer.parseInt(numberOfSegmentsField.getText());
            addedSegments = 0;
            outputArea.appendText("Process Created\n");
        });

        addSegmentButton.setOnAction(e -> {
            if (currentProcess == null) {
                outputArea.appendText("Create Process First\n");
                return;
            }
            if (addedSegments >= expectedSegments) {
                outputArea.appendText("All Segments Added\n");
                return;
            }
            currentProcess.addSegment(
                    new Segment(
                            segmentNameField.getText(),
                            Integer.parseInt(segmentSizeField.getText())
                    )
            );
            addedSegments++;
            outputArea.appendText("Segment Added\n");
            segmentNameField.clear();
            segmentSizeField.clear();
        });

        allocateButton.setOnAction(e -> {
            if (currentProcess == null) {
                outputArea.appendText("No Process Created\n");
                return;
            }
            if (addedSegments < expectedSegments) {
                outputArea.appendText("Add All Segments First\n");
                return;
            }
            if (methodBox.getValue() == null) {
                outputArea.appendText("Choose Allocation Method\n");
                return;
            }
            boolean allocated = methodBox.getValue().equals("First Fit")
                    ? manager.allocateFirstFit(currentProcess)
                    : manager.allocateBestFit(currentProcess);
            if (allocated)
                outputArea.appendText(currentProcess.processName + " Allocated\n");
            else
                outputArea.appendText(currentProcess.processName + " Does Not Fit\n");
            drawMemory();
            updateSegmentTable();

            currentProcess = null;
            expectedSegments = 0;
            addedSegments = 0;
        });
        
        deallocateButton.setOnAction(e -> {
            manager.deallocateProcess(deallocateField.getText());
            outputArea.appendText("Process Deallocated\n");
            drawMemory();
            updateSegmentTable();
            deallocateField.clear();
        });
        
        HBox memoryBox = new HBox(10, memoryField, createMemoryButton);
        HBox holeBox = new HBox(10, holeStartField, holeSizeField, addHoleButton);
        HBox processBox = new HBox(10, processNameField, numberOfSegmentsField, createProcessButton);
        HBox segmentBox = new HBox(10, segmentNameField, segmentSizeField, addSegmentButton);
        HBox allocationBox = new HBox(10, methodBox, allocateButton);
        HBox deallocateBox = new HBox(10, deallocateField, deallocateButton);
        VBox leftSide = new VBox(15,
                memoryBox, holeBox, processBox,
                segmentBox, allocationBox,
                deallocateBox, outputArea);
        leftSide.setPadding(new Insets(20));
        VBox rightSide = new VBox(10,
                new Label("Memory Layout"),
                memoryView,
                new Label("Segment Tables"),
                segmentTableArea);
        rightSide.setPadding(new Insets(20));
        Scene scene = new Scene(new HBox(20, leftSide, rightSide), 1400, 800);
        stage.setTitle("Memory Allocation Project");
        stage.setScene(scene);
        stage.show();
    }

    public void drawMemory() {

        memoryView.getChildren().clear();
        if (manager == null) return;
        ArrayList<MemoryItem> items = new ArrayList<>();
        for (Hole h : manager.getHoles())
            items.add(new MemoryItem(h.start, h.size, "Hole"));
        for (Process p : manager.getProcesses())
            for (Segment s : p.segments)
                items.add(new MemoryItem(s.baseAddress, s.size, p.processName + " - " + s.name));
        items.sort((a, b) -> a.start - b.start);
        for (MemoryItem item : items) {
            double height = Math.max(35, (item.size * 500.0) / manager.totalMemorySize);
            Rectangle rect = new Rectangle(340, height);
            rect.setFill(item.name.equals("Hole") ? Color.LIGHTGRAY : Color.LIGHTBLUE);
            rect.setStroke(Color.BLACK);
            Label label = new Label(
                    item.start + " - " + (item.start + item.size)
                            + " | " + item.name
                            + " | Size: " + item.size
            );
            memoryView.getChildren().add(new StackPane(rect, label));
        }
    }

    public void updateSegmentTable() {
        segmentTableArea.clear();
        segmentTableArea.appendText("===== Segment Tables =====\n");
        if (manager == null || manager.getProcesses().isEmpty()) {
            segmentTableArea.appendText("No Allocated Processes\n");
            return;
        }
        for (Process p : manager.getProcesses()) {
            segmentTableArea.appendText("\nProcess: " + p.processName + "\n");
            segmentTableArea.appendText("Segment\tBase\tSize\n");
            for (Segment s : p.segments)
                segmentTableArea.appendText(
                        s.name + "\t\t" + s.baseAddress + "\t" + s.size + "\n"
                );
        }
    }

    static class MemoryItem {
        int start, size;
        String name;
        MemoryItem(int start, int size, String name) {
            this.start = start;
            this.size = size;
            this.name = name;
        }
    }

    public static void main(String[] args) {
        launch();
    }
}