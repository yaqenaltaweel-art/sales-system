package com.example.datab;



import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerHomeView {

    private String customerId;

    public CustomerHomeView(String customerId) {
        this.customerId = customerId;
    }

    public void show(Stage stage) {
        stage.setTitle("Customer Portal");

        Label title = new Label("Customer Portal");
        Label info = new Label("Customer ID: " + customerId);

        Button logout = new Button("Logout");
       // logout.setOnAction(e -> new LoginView().show(stage));

        VBox root = new VBox(12, title, info, logout);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.CENTER);

        stage.setScene(new Scene(root, 500, 250));
        stage.show();
    }
}

