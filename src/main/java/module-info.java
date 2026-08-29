module com.example.datab {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.datab to javafx.fxml;
    exports com.example.datab;
}