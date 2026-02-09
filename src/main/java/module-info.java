module com.example.szakdoga {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.desktop;
    requires org.apache.poi.ooxml;


    opens com.example.szakdoga to javafx.fxml;
    exports com.example.szakdoga;
    exports com.example.szakdoga.controllers;
    opens com.example.szakdoga.controllers to javafx.fxml;
}