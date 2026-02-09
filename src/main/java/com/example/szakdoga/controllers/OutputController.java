package com.example.szakdoga.controllers;

import com.example.szakdoga.GAFinished;
import com.example.szakdoga.GaThread;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

import java.awt.*;
import java.io.File;
import java.io.IOException;

public class OutputController {

    @FXML
    Button classButton,
            teacherButton,
            redoButton;

    @FXML
    Label label, errorLabel;
    String waiting = "Kérem várjon, amíg az algoritmus fut.";
    String done = "Az órarendeket a bal oldalon található gombokkal tudja megnyitni. Ha nem felelne meg az órarend, akkor az Újra gombbal futtathatja újra az algoritmust.";

    @FXML
    private void initialize(){
        label.setWrapText(true);
        teacherButton.setOnAction(actionEvent -> {
            File file = new File("teachers.xlsx");
            try {
                Desktop.getDesktop().open(file);
            } catch (IOException e) {
                errorLabel.setText("Kérem ellenőrizze, hogy a teachers.xlsx nincs megnyitva.");
            }
        });
        classButton.setOnAction(actionEvent -> {
            File file = new File("classes.xlsx");
            try {
                Desktop.getDesktop().open(file);
            } catch (IOException e) {
                errorLabel.setText("Kérem ellenőrizze, hogy a classes.xlsx nincs megnyitva.");
            }
        });
        redoButton.setOnAction(actionEvent -> {
            label.setText(waiting);
            errorLabel.setText("Kérem figyeljen, hogy ne legyenek megynitva a fájlok.");
            GAFinished gaFinished = new GAFinished() {
                @Override
                public void onDone(int generation) {
                    Platform.runLater(()->label.setText(done));
                }
            };
            new GaThread(gaFinished).start();
        });
    }
}
