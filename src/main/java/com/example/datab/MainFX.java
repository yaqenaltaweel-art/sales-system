package com.example.datab;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;


public class MainFX extends Application {

    @Override
    public void start(Stage stage) {

        TabPane tabs = new TabPane();

        tabs.getTabs().add(new BranchTab().getTab());
        tabs.getTabs().add(new WarehouseTab().getTab());
        tabs.getTabs().add(new SupplierTab().getTab());
        tabs.getTabs().add(new ProductTab().getTab());
        tabs.getTabs().add(new CustomerTab().getTab());
        tabs.getTabs().add(new ReportsTab().getTab());
        tabs.getTabs().add(new SaleTab().getTab());




        stage.setTitle("Sales System ");
        Scene scene = new Scene(tabs);
        scene.getStylesheets().add(
                getClass().getResource("/styles2.css").toExternalForm()
        );

        stage.setScene(scene);

        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}
