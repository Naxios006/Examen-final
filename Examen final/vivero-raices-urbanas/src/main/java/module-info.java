module com.example.viveroraicesurbanas {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.example.viveroraicesurbanas to javafx.fxml;
    exports com.example.viveroraicesurbanas;
    requires java.sql;
    opens com.example.viveroraicesurbanas.controller to javafx.fxml;
    opens com.example.viveroraicesurbanas.model to javafx.base;
}