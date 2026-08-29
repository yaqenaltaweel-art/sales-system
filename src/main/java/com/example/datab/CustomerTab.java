package com.example.datab;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class CustomerTab {

    public Tab getTab() {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(
                "View All Customers",
                "Customers who live in the West Bank",
                "Total purchase amount per customer",
                "Customers who made more than three purchases"
        );
        combo.setValue("View All Customers");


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

        Tab tab = new Tab("Customers");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    // ================= LOAD QUERIES =================
    private void loadQuery(String q, TableView<Object[]> table) {

        table.getItems().clear();
        table.getColumns().clear();

        if (q.equals("View All Customers")) {

            DBUtil.addColumn(table, "Customer ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Phone", 2);
            DBUtil.addColumn(table, "Region", 3);

            DBUtil.runQuery("SELECT CustomerID, Name, ContactInfo, Region FROM Customer", table, 4);

        } else if (q.equals("Customers who live in the West Bank")) {

            DBUtil.addColumn(table, "Customer ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Region", 2);

            DBUtil.runQuery(
                    "SELECT CustomerID, Name, Region FROM Customer WHERE Region LIKE '%West Bank%'",
                    table,
                    3
            );

        } else if (q.equals("Total purchase amount per customer")) {

            DBUtil.addColumn(table, "Customer", 0);
            DBUtil.addColumn(table, "Total Spent", 1);

            DBUtil.runQuery("""
				SELECT c.Name, SUM(s.TotalAmount)
				FROM Customer c
				JOIN Sale s ON c.CustomerID = s.CustomerID
				GROUP BY c.Name
				""", table, 2);

        } else {

            DBUtil.addColumn(table, "Customer ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Purchases", 2);

            DBUtil.runQuery("""
				SELECT c.CustomerID, c.Name, COUNT(s.SaleID)
				FROM Customer c
				JOIN Sale s ON s.CustomerID = c.CustomerID
				GROUP BY c.CustomerID, c.Name
				HAVING COUNT(s.SaleID) > 3
				ORDER BY COUNT(s.SaleID) DESC
				""", table, 3);
        }
    }


    // ================= ADD =================
    private void openAddDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Add Customer");

        TextField id = new TextField();
        id.setPromptText("Customer ID");

        TextField name = new TextField();
        name.setPromptText("Name");

        TextField phone = new TextField();
        phone.setPromptText("Phone (059xxxxxxx or 056xxxxxxx)");

        TextField region = new TextField();
        region.setPromptText("Region");

        Button save = new Button("Save");

        save.setOnAction(e -> {

            if (id.getText().isBlank() || name.getText().isBlank() || phone.getText().isBlank()
                    || region.getText().isBlank()) {
                DialogUtil.error("All fields are required.");
                return;
            }

            try {
                Integer.parseInt(id.getText());
            } catch (NumberFormatException ex) {
                DialogUtil.error("Customer ID must be a number.");
                return;
            }

            if (customerExists(id.getText())) {
                DialogUtil.error("Customer ID already exists.");
                return;
            }

            if (!isValidPhone(phone.getText())) {
                DialogUtil.error("Invalid Phone Number",
                        "Phone must:\n- Start with 059 or 056\n- Be exactly 10 digits");
                return;
            }

            DBUtil.executeUpdate("INSERT INTO Customer (CustomerID, Name, ContactInfo, Region) VALUES (?, ?, ?, ?)",
                    id.getText(), name.getText(), phone.getText(), region.getText());

            loadQuery("View All Customers", table);
            DialogUtil.info("Success", "Customer added successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Add New Customer"), id, name, phone, region, save);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    // ================= UPDATE =================
    private void openUpdateDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Update Customer");

        Label info = new Label("Update by Customer ID");

        TextField id = new TextField();
        id.setPromptText("Customer ID");

        TextField name = new TextField();
        name.setPromptText("New Name");

        TextField phone = new TextField();
        phone.setPromptText("New Phone (059xxxxxxx or 056xxxxxxx)");

        TextField region = new TextField();
        region.setPromptText("New Region");

        Button update = new Button("Update");

        update.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Customer ID is required.");
                return;
            }

            if (!customerExists(id.getText())) {
                DialogUtil.error("Customer ID does not exist.");
                return;
            }

            if (!phone.getText().isBlank() && !isValidPhone(phone.getText())) {
                DialogUtil.error("Invalid Phone Number",
                        "Phone must:\n- Start with 059 or 056\n- Be exactly 10 digits");
                return;
            }

            DBUtil.executeUpdate("UPDATE Customer SET Name=?, ContactInfo=?, Region=? WHERE CustomerID=?",
                    name.getText(), phone.getText(), region.getText(), id.getText());

            loadQuery("View All Customers", table);
            DialogUtil.info("Success", "Customer updated successfully.");
            d.close();
        });

        VBox v = new VBox(10, info, id, name, phone, region, update);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    // ================= DELETE =================
    private void openDeleteDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Delete Customer");

        Label info = new Label("Delete by Customer ID");

        TextField id = new TextField();
        id.setPromptText("Customer ID");

        Button del = new Button("Delete");

        del.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Customer ID is required.");
                return;
            }

            if (!customerExists(id.getText())) {
                DialogUtil.error("Customer ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("DELETE FROM Customer WHERE CustomerID=?", id.getText());

            loadQuery("View All Customers", table);
            DialogUtil.info("Success", "Customer deleted successfully.");
            d.close();
        });

        VBox v = new VBox(10, info, id, del);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 360, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    // ================= SEARCH =================
    private void openSearchDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Search Customer");

        Label info = new Label("Search by Customer ID OR Name");

        TextField key = new TextField();
        key.setPromptText("Customer ID or Name");

        Button search = new Button("Search");

        search.setOnAction(e -> {

            table.getColumns().clear();
            DBUtil.addColumn(table, "Customer ID", 0);
            DBUtil.addColumn(table, "Name", 1);
            DBUtil.addColumn(table, "Phone", 2);
            DBUtil.addColumn(table, "Region", 3);

            DBUtil.runPreparedQuery("""
					SELECT CustomerID, Name, ContactInfo, Region
					FROM Customer
					WHERE CustomerID LIKE ?
					   OR Name LIKE ?
					""", table, 4, "%" + key.getText() + "%", "%" + key.getText() + "%");

            if (table.getItems().isEmpty()) {
                DialogUtil.info("Not Found", "No customers match your search.");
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

    // ================= HELPERS =================
    private boolean customerExists(String id) {
        return DBUtil.exists("SELECT COUNT(*) FROM Customer WHERE CustomerID = ?", id);
    }

    private boolean isValidPhone(String phone) {
        return phone.matches("^(059|056)[0-9]{7}$");
    }

}
