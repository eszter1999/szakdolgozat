package com.example.szakdoga;

import com.example.szakdoga.algorithm.ExcelExport;
import com.example.szakdoga.algorithm.GeneticAlgorithm;
import com.example.szakdoga.algorithm.Population;
import com.example.szakdoga.algorithm.Timetable;
import com.example.szakdoga.algorithm.data.RoomType;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;

public class MainApplication extends Application {
    private static Stage stage;

    @Override
    public void start(Stage stage) throws IOException {
        this.stage = stage;
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("input-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 800, 600);
        stage.setTitle("Gimnáziumi Órarend Tervező");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }


}