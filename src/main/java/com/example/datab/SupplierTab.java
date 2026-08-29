package com.example.datab;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SupplierTab {

    public Tab getTab() {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(
                "Suppliers and the raw materials they provide",
                "View Suppliers Only",
                "Total number of suppliers in the system",
                "Raw materials that have a quantity less than 50"
        );
        combo.setValue("Suppliers and the raw materials they provide");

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

        Tab tab = new Tab("Suppliers");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    private void loadQuery(String q, TableView<Object[]> table) {

        table.getItems().clear();
        table.getColumns().clear();

        if (q.equals("Suppliers and the raw materials they provide")) {

            DBUtil.addColumn(table, "Supplier ID", 0);
            DBUtil.addColumn(table, "Supplier Name", 1);
            DBUtil.addColumn(table, "Material", 2);
            DBUtil.addColumn(table, "Quantity", 3);

            DBUtil.runQuery("""
					SELECT s.SupplierID,
					       s.Name,
					       r.Name,
					       r.Quantity
					FROM Supplier s
					JOIN RawMaterial r
					  ON s.SupplierID = r.SupplierID
					""", table, 4);

        } else if (q.equals("View Suppliers Only")) {

            DBUtil.addColumn(table, "Supplier ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Phone", 2);
            DBUtil.addColumn(table, "Email", 3);

            DBUtil.runQuery("SELECT SupplierID, Name, Phone, Email FROM Supplier", table, 4);

        } else if (q.equals("Total number of suppliers in the system")) {

            DBUtil.addColumn(table, "Total Suppliers", 0);
            DBUtil.runQuery("SELECT COUNT(*) FROM Supplier", table, 1);

        } else {

            DBUtil.addColumn(table, "Material ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Quantity", 2);
            DBUtil.addColumn(table, "Quality Rate", 3);
            DBUtil.addColumn(table, "Cost", 4);
            DBUtil.addColumn(table, "Supplier ID", 5);

            DBUtil.runQuery("""
					SELECT MaterialID, Name, Quantity, QualityRate, Cost, SupplierID
					FROM RawMaterial
					WHERE Quantity < 50
					ORDER BY Quantity
					""", table, 6);
        }
    }

    private void openAddDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Add Supplier");

        TextField id = new TextField();
        id.setPromptText("Supplier ID");

        TextField name = new TextField();
        name.setPromptText("Name");

        TextField phone = new TextField();
        phone.setPromptText("Phone (059xxxxxxx)");

        TextField email = new TextField();
        email.setPromptText("Email");

        Button save = new Button("Save");

        save.setOnAction(e -> {

            if (id.getText().isBlank() || name.getText().isBlank()) {
                DialogUtil.error("Supplier ID and Name are required.");
                return;
            }

            try {
                Integer.parseInt(id.getText());
            } catch (NumberFormatException ex) {
                DialogUtil.error("Supplier ID must be a number.");
                return;
            }

            if (!isValidPhone(phone.getText())) {
                DialogUtil.error("Phone must start with 059 or 056 and be 10 digits.");
                return;
            }

            if (!isValidEmail(email.getText())) {
                DialogUtil.error("Invalid email format.");
                return;
            }

            if (supplierExists(id.getText())) {
                DialogUtil.error("Supplier ID already exists.");
                return;
            }

            DBUtil.executeUpdate("INSERT INTO Supplier (SupplierID, Name, Phone, Email) VALUES (?, ?, ?, ?)",
                    id.getText(), name.getText(), phone.getText(), email.getText());

            loadQuery("View Suppliers Only", table);
            DialogUtil.info("Success", "Supplier added successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Add New Supplier"), id, name, phone, email, save);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private void openUpdateDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Update Supplier");

        TextField id = new TextField();
        id.setPromptText("Supplier ID");

        TextField name = new TextField();
        name.setPromptText("New Name");

        TextField phone = new TextField();
        phone.setPromptText("New Phone");

        TextField email = new TextField();
        email.setPromptText("New Email");

        Button update = new Button("Update");

        update.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Supplier ID is required.");
                return;
            }

            if (!supplierExists(id.getText())) {
                DialogUtil.error("Supplier ID does not exist.");
                return;
            }

            if (!phone.getText().isBlank() && !isValidPhone(phone.getText())) {
                DialogUtil.error("Phone must start with 059 or 056 and be 10 digits.");
                return;
            }

            if (!email.getText().isBlank() && !isValidEmail(email.getText())) {
                DialogUtil.error("Invalid email format.");
                return;
            }

            DBUtil.executeUpdate("UPDATE Supplier SET Name=?, Phone=?, Email=? WHERE SupplierID=?",
                    name.getText(), phone.getText(), email.getText(), id.getText());

            loadQuery("View Suppliers Only", table);
            DialogUtil.info("Success", "Supplier updated successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Update Supplier"), id, name, phone, email, update);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private void openDeleteDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Delete Supplier");

        TextField id = new TextField();
        id.setPromptText("Supplier ID");

        Button del = new Button("Delete");

        del.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Supplier ID is required.");
                return;
            }

            if (!supplierExists(id.getText())) {
                DialogUtil.error("Supplier ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("DELETE FROM Supplier WHERE SupplierID=?", id.getText());

            loadQuery("View Suppliers Only", table);
            DialogUtil.info("Success", "Supplier deleted successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Delete Supplier"), id, del);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private void openSearchDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Search Supplier");

        Label hint = new Label("Search by Supplier ID or Supplier Name");

        TextField key = new TextField();
        key.setPromptText("ID or Name");

        Button search = new Button("Search");

        search.setOnAction(e -> {

            if (key.getText().isBlank()) {
                DialogUtil.error("Please enter Supplier ID or Name.");
                return;
            }

            table.getColumns().clear();
            DBUtil.addColumn(table, "Supplier ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Phone", 2);
            DBUtil.addColumn(table, "Email", 3);

            DBUtil.runPreparedQuery("""
					SELECT SupplierID, Name, Phone, Email
					FROM Supplier
					WHERE SupplierID = ?
					   OR Name LIKE ?
					""", table, 4, key.getText(), "%" + key.getText() + "%");

            if (table.getItems().isEmpty()) {
                DialogUtil.info("Not Found", "No supplier found with this ID or Name.");
            }

            d.close();
        });

        VBox v = new VBox(10, hint, key, search);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("^(059|056)\\d{7}$");
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    private boolean supplierExists(String id) {
        return DBUtil.exists("SELECT COUNT(*) FROM Supplier WHERE SupplierID = ?", id);
    }
}
