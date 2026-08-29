package com.example.datab;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ProductTab {

    public Tab getTab() {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(
                "View All Products",
                "Products that were not produced during the last 10 days",
                "Number of production batches made for each product"
        );
        combo.setValue("View All Products");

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

        Tab tab = new Tab("Products");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    private void loadQuery(String q, TableView<Object[]> table) {

        table.getItems().clear();
        table.getColumns().clear();

        if (q.equals("View All Products")) {

            DBUtil.addColumn(table, "Product ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Category", 2);
            DBUtil.addColumn(table, "Size", 3);
            DBUtil.addColumn(table, "Unit Price", 4);
            DBUtil.addColumn(table, "Is Active", 5);

            DBUtil.runQuery("""
					SELECT ProductID, Name, Category, Size, UnitPrice, IsActive
					FROM product
					""", table, 6);

        } else if (q.equals("Products that were not produced during the last 10 days")) {

            DBUtil.addColumn(table, "Product ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Last Production Date", 2);

            DBUtil.runQuery("""
					SELECT p.ProductID,
					       p.Name,
					       MAX(pb.ProductionDate) AS LastProductionDate
					FROM product p
					LEFT JOIN productionbatch pb ON pb.ProductID = p.ProductID
					GROUP BY p.ProductID, p.Name
					HAVING MAX(pb.ProductionDate) IS NULL
					    OR MAX(pb.ProductionDate) < (CURDATE() - INTERVAL 10 DAY)
					ORDER BY LastProductionDate
					""", table, 3);

        } else {

            DBUtil.addColumn(table, "Product ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Batches Count", 2);

            DBUtil.runQuery("""
					SELECT p.ProductID,
					       p.Name,
					       COUNT(pb.BatchID) AS BatchesCount
					FROM product p
					LEFT JOIN productionbatch pb ON pb.ProductID = p.ProductID
					GROUP BY p.ProductID, p.Name
					ORDER BY COUNT(pb.BatchID) DESC
					""", table, 3);
        }
    }

    private void openAddDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Add Product");

        TextField id = new TextField();
        id.setPromptText("Product ID");

        TextField name = new TextField();
        name.setPromptText("Name");

        TextField category = new TextField();
        category.setPromptText("Category");

        TextField size = new TextField();
        size.setPromptText("Size");

        TextField unitPrice = new TextField();
        unitPrice.setPromptText("Unit Price");

        TextField isActive = new TextField();
        isActive.setPromptText("IsActive (0 or 1)");

        Button save = new Button("Save");

        save.setOnAction(e -> {

            if (id.getText().isBlank() || name.getText().isBlank()) {
                DialogUtil.error("Product ID and Name are required.");
                return;
            }

            try {
                Integer.parseInt(id.getText());
            } catch (NumberFormatException ex) {
                DialogUtil.error("Product ID must be a number.");
                return;
            }

            try {
                Double.parseDouble(unitPrice.getText());
            } catch (Exception ex) {
                DialogUtil.error("Unit Price must be a valid number.");
                return;
            }

            if (!isActive.getText().equals("0") && !isActive.getText().equals("1")) {
                DialogUtil.error("IsActive must be 0 or 1.");
                return;
            }

            if (DBUtil.exists("SELECT COUNT(*) FROM product WHERE ProductID = ?", id.getText())) {
                DialogUtil.error("Product ID already exists.");
                return;
            }

            DBUtil.executeUpdate("""
					INSERT INTO product (ProductID, Name, Category, Size, UnitPrice, IsActive)
					VALUES (?, ?, ?, ?, ?, ?)
					""",
                    id.getText(),
                    name.getText(),
                    category.getText(),
                    size.getText(),
                    unitPrice.getText(),
                    isActive.getText()
            );

            loadQuery("View All Products", table);
            DialogUtil.info("Success", "Product added successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Add New Product"), id, name, category, size, unitPrice, isActive, save);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    private void openUpdateDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Update Product");

        TextField id = new TextField();
        id.setPromptText("Product ID");

        TextField name = new TextField();
        name.setPromptText("New Name");

        TextField category = new TextField();
        category.setPromptText("New Category");

        TextField size = new TextField();
        size.setPromptText("New Size");

        TextField unitPrice = new TextField();
        unitPrice.setPromptText("New Unit Price");

        TextField isActive = new TextField();
        isActive.setPromptText("New IsActive (0 or 1)");

        Button update = new Button("Update");

        update.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Product ID is required.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM product WHERE ProductID = ?", id.getText())) {
                DialogUtil.error("Product ID does not exist.");
                return;
            }

            if (!unitPrice.getText().isBlank()) {
                try {
                    Double.parseDouble(unitPrice.getText());
                } catch (Exception ex) {
                    DialogUtil.error("Unit Price must be a valid number.");
                    return;
                }
            }

            if (!isActive.getText().isBlank() && !isActive.getText().equals("0") && !isActive.getText().equals("1")) {
                DialogUtil.error("IsActive must be 0 or 1.");
                return;
            }

            DBUtil.executeUpdate("""
					UPDATE product
					SET Name = ?,
					    Category = ?,
					    Size = ?,
					    UnitPrice = ?,
					    IsActive = ?
					WHERE ProductID = ?
					""",
                    name.getText(),
                    category.getText(),
                    size.getText(),
                    unitPrice.getText(),
                    isActive.getText(),
                    id.getText()
            );

            loadQuery("View All Products", table);
            DialogUtil.info("Success", "Product updated successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Update Product"), id, name, category, size, unitPrice, isActive, update);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    private void openDeleteDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Delete Product");

        TextField id = new TextField();
        id.setPromptText("Product ID");

        Button del = new Button("Delete");

        del.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Product ID is required.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM product WHERE ProductID = ?", id.getText())) {
                DialogUtil.error("Product ID does not exist.");
                return;
            }

            try {
                DBUtil.executeUpdate("DELETE FROM product WHERE ProductID = ?", id.getText());
            } catch (Exception ex) {
                DialogUtil.error("Delete failed. This product may be referenced by batches or sales details.");
                return;
            }

            loadQuery("View All Products", table);
            DialogUtil.info("Success", "Product deleted successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Delete Product"), id, del);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    private void openSearchDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Search Product");

        Label info = new Label("Search by Product ID or Name");

        TextField key = new TextField();
        key.setPromptText("ID or Name");

        Button search = new Button("Search");

        search.setOnAction(e -> {

            if (key.getText().isBlank()) {
                DialogUtil.error("Please enter Product ID or Name.");
                return;
            }

            table.getItems().clear();
            table.getColumns().clear();

            DBUtil.addColumn(table, "Product ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Category", 2);
            DBUtil.addColumn(table, "Size", 3);
            DBUtil.addColumn(table, "Unit Price", 4);
            DBUtil.addColumn(table, "Is Active", 5);

            DBUtil.runPreparedQuery("""
					SELECT ProductID, Name, Category, Size, UnitPrice, IsActive
					FROM product
					WHERE ProductID = ?
					   OR Name LIKE ?
					""", table, 6, key.getText(), "%" + key.getText() + "%");

            if (table.getItems().isEmpty()) {
                DialogUtil.info("Not Found", "No products match your search.");
            }

            d.close();
        });

        VBox v = new VBox(10, info, key, search);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }
}
