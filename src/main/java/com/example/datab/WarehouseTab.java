package com.example.datab;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class WarehouseTab {

    public Tab getTab() {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(
                "View All Warehouses",
                "Products stored in each warehouse"
        );
        combo.setValue("View All Warehouses");

        TableView<Object[]> table = new TableView<>();

        Button load = new Button("Load");
        Button add = new Button("Add");
        Button update = new Button("Update");
        Button delete = new Button("Delete");
        Button search = new Button("Search");

        load.setOnAction(e -> loadQuery(combo.getValue(), table));
        add.setOnAction(e -> openAddDialog(table));
        update.setOnAction(e -> openUpdateDialog(table));
        delete.setOnAction(e -> openDeleteDialog(table));
        search.setOnAction(e -> openSearchDialog(table));

        HBox actions = new HBox(10, add, update, delete, search);
        actions.setAlignment(Pos.CENTER);

        VBox layout = new VBox(12, combo, load, table, actions);
        layout.setPadding(new Insets(15));

        Tab tab = new Tab("Warehouses");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    private void loadQuery(String q, TableView<Object[]> table) {

        table.getItems().clear();
        table.getColumns().clear();

        if (q.equals("View All Warehouses")) {

            DBUtil.addColumn(table, "Warehouse ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Description", 2);
            DBUtil.addColumn(table, "Branch ID", 3);

            DBUtil.runQuery("""
					SELECT WarehouseID, Name, Description, BranchID
					FROM warehouse
					""", table, 4);

        } else {

            DBUtil.addColumn(table, "Warehouse ID", 0);
            DBUtil.addColumn(table, "Warehouse Name", 1);
            DBUtil.addColumn(table, "Product ID", 2);
            DBUtil.addColumn(table, "Product Name", 3);
            DBUtil.addColumn(table, "Total Quantity", 4);

            DBUtil.runQuery("""
    SELECT
    w.WarehouseID,
    w.Name        AS WarehouseName,
    p.ProductID,
    p.Name        AS ProductName,
    SUM(pb.Quantity) AS TotalQuantity
    FROM warehouse w
    JOIN productionbatch pb
    ON pb.WarehouseID = w.WarehouseID
    JOIN product p
    ON p.ProductID = pb.ProductID
    GROUP BY
    w.WarehouseID,
    w.Name,
    p.ProductID,
    p.Name
    ORDER BY
    w.WarehouseID,
    p.ProductID
        """, table, 5);
        }
    }

    private void openAddDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Add Warehouse");

        TextField id = new TextField();
        id.setPromptText("Warehouse ID");

        TextField name = new TextField();
        name.setPromptText("Name");

        TextField desc = new TextField();
        desc.setPromptText("Description");

        TextField branchId = new TextField();
        branchId.setPromptText("Branch ID");

        Button save = new Button("Save");

        save.setOnAction(e -> {

            if (id.getText().isBlank() || name.getText().isBlank()) {
                DialogUtil.error("Warehouse ID and Name are required.");
                return;
            }

            try {
                Integer.parseInt(id.getText());
            } catch (NumberFormatException ex) {
                DialogUtil.error("Warehouse ID must be a number.");
                return;
            }

            if (!branchId.getText().isBlank()) {
                try {
                    Integer.parseInt(branchId.getText());
                } catch (NumberFormatException ex) {
                    DialogUtil.error("Branch ID must be a number.");
                    return;
                }

                if (!DBUtil.exists("SELECT COUNT(*) FROM branch WHERE BranchID = ?", branchId.getText())) {
                    DialogUtil.error("Branch ID does not exist.");
                    return;
                }
            }

            if (DBUtil.exists("SELECT COUNT(*) FROM warehouse WHERE WarehouseID = ?", id.getText())) {
                DialogUtil.error("Warehouse ID already exists.");
                return;
            }

            DBUtil.executeUpdate("""
					INSERT INTO warehouse (WarehouseID, Name, Description, BranchID)
					VALUES (?, ?, ?, ?)
					""",
                    id.getText(),
                    name.getText(),
                    desc.getText(),
                    branchId.getText().isBlank() ? null : branchId.getText()
            );

            loadQuery("View All Warehouses", table);
            DialogUtil.info("Success", "Warehouse added successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Add New Warehouse"), id, name, desc, branchId, save);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 400, 360);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private void openUpdateDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Update Warehouse");

        TextField id = new TextField();
        id.setPromptText("Warehouse ID");

        TextField name = new TextField();
        name.setPromptText("New Name");

        TextField desc = new TextField();
        desc.setPromptText("New Description");

        TextField branchId = new TextField();
        branchId.setPromptText("New Branch ID");

        Button update = new Button("Update");

        update.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Warehouse ID is required.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM warehouse WHERE WarehouseID = ?", id.getText())) {
                DialogUtil.error("Warehouse ID does not exist.");
                return;
            }

            if (!branchId.getText().isBlank()) {
                try {
                    Integer.parseInt(branchId.getText());
                } catch (NumberFormatException ex) {
                    DialogUtil.error("Branch ID must be a number.");
                    return;
                }

                if (!DBUtil.exists("SELECT COUNT(*) FROM branch WHERE BranchID = ?", branchId.getText())) {
                    DialogUtil.error("Branch ID does not exist.");
                    return;
                }
            }

            DBUtil.executeUpdate("""
				    UPDATE warehouse
					SET Name = ?,
					    Description = ?,
					    BranchID = ?
					WHERE WarehouseID = ?
					""",
                    name.getText(),
                    desc.getText(),
                    branchId.getText().isBlank() ? null : branchId.getText(),
                    id.getText()
            );

            loadQuery("View All Warehouses", table);
            DialogUtil.info("Success", "Warehouse updated successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Update Warehouse"), id, name, desc, branchId, update);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 380);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private void openDeleteDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Delete Warehouse");

        TextField id = new TextField();
        id.setPromptText("Warehouse ID");

        Button del = new Button("Delete");

        del.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Warehouse ID is required.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM warehouse WHERE WarehouseID = ?", id.getText())) {
                DialogUtil.error("Warehouse ID does not exist.");
                return;
            }

            try {
                DBUtil.executeUpdate("DELETE FROM warehouse WHERE WarehouseID = ?", id.getText());
            } catch (Exception ex) {
                DialogUtil.error("Delete failed. This warehouse may be referenced by production batches.");
                return;
            }

            loadQuery("View All Warehouses", table);
            DialogUtil.info("Success", "Warehouse deleted successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Delete Warehouse"), id, del);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 400, 360);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private void openSearchDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Search Warehouse");

        Label info = new Label("Search by Warehouse ID or Name");

        TextField key = new TextField();
        key.setPromptText("ID or Name");

        Button search = new Button("Search");

        search.setOnAction(e -> {

            if (key.getText().isBlank()) {
                DialogUtil.error("Please enter Warehouse ID or Name.");
                return;
            }

            table.getItems().clear();
            table.getColumns().clear();

            DBUtil.addColumn(table, "Warehouse ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Description", 2);
            DBUtil.addColumn(table, "Branch ID", 3);

            DBUtil.runPreparedQuery("""
					SELECT WarehouseID, Name, Description, BranchID
					FROM warehouse
					WHERE WarehouseID = ?
					   OR Name LIKE ?
					""", table, 4, key.getText(), "%" + key.getText() + "%");

            if (table.getItems().isEmpty()) {
                DialogUtil.info("Not Found", "No warehouses match your search.");
            }

            d.close();
        });

        VBox v = new VBox(10, info, key, search);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 350);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }
}
