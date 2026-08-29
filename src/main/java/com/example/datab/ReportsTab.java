package com.example.datab;


import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

public class ReportsTab {

    public Tab getTab() {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll("Products price > 10", "Employees salary > 2000", "Total Quantity Produced",
                "Sales per Month");
        combo.setValue("Products price > 10");

        TableView<Object[]> table = new TableView<>();
        Button load = new Button("Load Report");

        load.setOnAction(e -> loadReport(combo.getValue(), table));

        VBox v = new VBox(12, combo, load, table);
        v.setPadding(new Insets(15));

        Tab tab = new Tab("Reports");
        tab.setClosable(false);
        tab.setContent(v);
        return tab;
    }

    private void loadReport(String q, TableView<Object[]> table) {

        table.getColumns().clear();

        switch (q) {

            case "Products price > 10" -> {
                DBUtil.addColumn(table, "Product ID", 0);
                DBUtil.addColumn(table, "Name", 1);
                DBUtil.addColumn(table, "Price", 2);
                DBUtil.runQuery("SELECT ProductID, Name, UnitPrice FROM Product WHERE UnitPrice > 10", table, 3);
            }

            case "Employees salary > 2000" -> {
                DBUtil.addColumn(table, "Employee ID", 0);
                DBUtil.addColumn(table, "Name", 1);
                DBUtil.addColumn(table, "Salary", 2);
                DBUtil.runQuery("SELECT EmployeeID, Name, Salary FROM Employee WHERE Salary > 2000", table, 3);
            }

            case "Total Quantity Produced" -> {
                DBUtil.addColumn(table, "Product", 0);
                DBUtil.addColumn(table, "Total Produced", 1);
                DBUtil.runQuery("""
					SELECT p.Name, SUM(pb.Quantity)
					FROM Product p
					JOIN ProductionBatch pb ON p.ProductID = pb.ProductID
					GROUP BY p.Name
					""", table, 2);
            }

            case "Sales per Month" -> {
                DBUtil.addColumn(table, "Month", 0);
                DBUtil.addColumn(table, "Sales Count", 1);
                DBUtil.runQuery("""
					SELECT MONTH(SaleDate), COUNT(SaleID)
					FROM Sale
					GROUP BY MONTH(SaleDate)
					ORDER BY MONTH(SaleDate)
					""", table, 2);
            }
        }
    }
}

