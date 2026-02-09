package com.example.szakdoga.controllers;

import com.example.szakdoga.GAFinished;
import com.example.szakdoga.GaThread;
import com.example.szakdoga.MainApplication;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;

public class InputController {
    enum fileName {teacher, room, timeslot, group, lesson}
    fileName type = fileName.teacher;

    @FXML
    private Button teachersButton,
            roomsButton,
            timeslotsButton,
            groupsButton,
            lessonButton,
            goButton,
            fileOpener;

    @FXML
    private Label titleLabel,
            fileDescription,
            errorLabel;
    private String teacherDesc = "<tanár neve>\n<tanár neve>\n...";
    private String roomDesc = "<szoba típusa>\t<szoba neve>\t<férőhelyek száma>\n<szoba típusa>\t<szoba neve>\t<férőhelyek száma>\n...\n\nTípus lehet: PE, CHEM, PHY, BIO, IT, NORMAL";
    private String timeslotDesc = "<napok száma amikor tanítás van>\n<1. napon az órák száma>\t<2. napon az órák száma>\t...\n<óra időpontja óó:pp - óó:pp formátumban>\n<óra időpontja>\n...";
    private String lessonsDesc = "<osztály>\t<tárgy>\t<heti hányszor>\t<tanár>\t<terem típus>\n<osztály>\t<tárgy>\t<heti hányszor>\t<tanár>\t<terem típus>\n...";
    private String groupDesc = "<osztáy>\t<osztály létszám>\n<oszály>\t<osztály létszám>\n...";
    private String starter = "A fájl formulája legyen:\n\n";
    private String wait = "Kerem várjon, amíg az algoritmus lefut.\nNe zárja be a programot.";

    @FXML
    private void initialize(){
        everyButtonDisable(false);
        fileDescription.setText(starter+teacherDesc);
        fileOpener.setOnAction(actionEvent -> {
            Desktop desktop = Desktop.getDesktop();
            File file;
            try {
                switch (type){
                    case teacher:
                        file = new File(ClassLoader.getSystemResource("teachers.txt").toURI());
                        break;
                    case room:
                        file = new File(ClassLoader.getSystemResource("rooms.txt").toURI());
                        break;
                    case group:
                        file = new File(ClassLoader.getSystemResource("groups.txt").toURI());
                        break;
                    case lesson:
                        file = new File(ClassLoader.getSystemResource("lessons.txt").toURI());
                        break;
                    case timeslot:
                        file = new File(ClassLoader.getSystemResource("timeslots.txt").toURI());
                        break;
                    default:
                        file=null;
                }
                desktop.edit(file);
            } catch (IOException | URISyntaxException e) {
                errorLabel.setText("Kérem bizonyosodjon meg hogy a helyükön (resources mappa) vannak a következő fájlok:\nteachers.txt\trooms.txt\tgroups.txt\tlessons.txt\ttimeslots.txt");
            }
        });
        goButton.setOnAction(actionEvent -> {
            GAFinished gaFinished = new GAFinished() {

                @Override
                public void onDone(int generation) {
                    Stage stage = (Stage) goButton.getScene().getWindow();
                    FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("output-view.fxml"));
                    try {
                        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
                        Platform.runLater(()->stage.setScene(scene));
                    } catch (IOException e) {
                        e.printStackTrace();
                    }
                    Platform.runLater(stage::show);

                }
            };
            new GaThread(gaFinished).start();
            everyButtonDisable(true);
            fileDescription.setText(wait);
        });
        teachersButton.setOnAction(event -> {
            type = fileName.teacher;
            fileDescription.setText(starter+teacherDesc);
            titleLabel.setText(teachersButton.getText());
        });
        roomsButton.setOnAction(event -> {
            type = fileName.room;
            fileDescription.setText(starter+roomDesc);
            titleLabel.setText(roomsButton.getText());
        });
        groupsButton.setOnAction(actionEvent -> {
            type = fileName.group;
            fileDescription.setText(starter+groupDesc);
            titleLabel.setText(groupsButton.getText());
        });
        timeslotsButton.setOnAction(actionEvent -> {
            type = fileName.timeslot;
            fileDescription.setText(starter+timeslotDesc);
            titleLabel.setText(timeslotsButton.getText());
        });
        lessonButton.setOnAction(actionEvent -> {
            type = fileName.lesson;
            fileDescription.setText(starter+lessonsDesc);
            titleLabel.setText(lessonButton.getText());
        });
    }

    private void everyButtonDisable(boolean b) {
        lessonButton.setDisable(b);
        timeslotsButton.setDisable(b);
        groupsButton.setDisable(b);
        roomsButton.setDisable(b);
        teachersButton.setDisable(b);
        goButton.setDisable(b);
        fileOpener.setDisable(b);
    }
}