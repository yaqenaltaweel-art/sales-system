package com.example.datab;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SaleTab {

    public Tab getTab() {

        TableView<Object[]> table = new TableView<>();

        Button load = new Button("View All Sales");
        Button add = new Button("Add Sale");
        Button delete = new Button("Delete Sale");
        Button search = new Button("Search");
        Button details = new Button("View Sale Details");

        load.setOnAction(e -> loadAllSales(table));
        add.setOnAction(e -> openAddSaleDialog(table));
        delete.setOnAction(e -> openDeleteDialog(table));
        search.setOnAction(e -> openSearchDialog(table));
        details.setOnAction(e -> openViewDetailsDialog());

        HBox actions = new HBox(10, add, delete, search, details);
        actions.setAlignment(Pos.CENTER);

        VBox layout = new VBox(12, load, table, actions);
        layout.setPadding(new Insets(15));

        Tab tab = new Tab("Sales");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    private void loadAllSales(TableView<Object[]> table) {

        table.getItems().clear();
        table.getColumns().clear();

        DBUtil.addColumn(table, "Sale ID", 0);
        DBUtil.addColumn(table, "Date", 1);
        DBUtil.addColumn(table, "Total Amount", 2);
        DBUtil.addColumn(table, "Employee ID", 3);
        DBUtil.addColumn(table, "Customer ID", 4);
        DBUtil.addColumn(table, "Warehouse ID", 5);

        DBUtil.runQuery("""
                SELECT SaleID, SaleDate, TotalAmount, EmployeeID, CustomerID, WarehouseID
                FROM Sale
                """, table, 6);
    }

    private void openAddSaleDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Add Sale");

        Label info = new Label("Create Sale (by IDs)");
        info.getStyleClass().add("crud-title");

        TextField saleId = new TextField();
        saleId.setPromptText("Sale ID");

        DatePicker date = new DatePicker();

        TextField customerId = new TextField();
        customerId.setPromptText("Customer ID");

        TextField employeeId = new TextField();
        employeeId.setPromptText("Employee ID");

        TextField warehouseId = new TextField();
        warehouseId.setPromptText("Warehouse ID");

        Button save = new Button("Save Sale");
        save.getStyleClass().add("btn-action");

        Button addDetails = new Button("Add Sale Details");
        addDetails.getStyleClass().add("btn-action");

        save.setOnAction(e -> {

            if (saleId.getText().isBlank() || date.getValue() == null
                    || customerId.getText().isBlank()
                    || employeeId.getText().isBlank()
                    || warehouseId.getText().isBlank()) {
                DialogUtil.error("All fields are required.");
                return;
            }

            if (DBUtil.exists("SELECT COUNT(*) FROM Sale WHERE SaleID = ?", saleId.getText())) {
                DialogUtil.error("Sale ID already exists.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM Customer WHERE CustomerID = ?", customerId.getText())) {
                DialogUtil.error("Customer ID does not exist.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM Employee WHERE EmployeeID = ?", employeeId.getText())) {
                DialogUtil.error("Employee ID does not exist.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM Warehouse WHERE WarehouseID = ?", warehouseId.getText())) {
                DialogUtil.error("Warehouse ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("""
                    INSERT INTO Sale (SaleID, SaleDate, TotalAmount, EmployeeID, CustomerID, WarehouseID)
                    VALUES (?, ?, 0, ?, ?, ?)
                    """,
                    saleId.getText(),
                    date.getValue().toString(),
                    employeeId.getText(),
                    customerId.getText(),
                    warehouseId.getText()
            );

            DialogUtil.info("Success", "Sale created. Now add Sale Details.");
            loadAllSales(table);
        });

        addDetails.setOnAction(e -> openAddSaleDetailDialog(saleId.getText()));

        VBox v = new VBox(10, info, saleId, date, customerId, employeeId, warehouseId, save, addDetails);
        v.setPadding(new Insets(15));
        v.getStyleClass().add("crud-dialog");

        Scene scene = new Scene(v, 340, 360);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.setScene(scene);
        d.show();
    }

    private void openAddSaleDetailDialog(String saleId) {

        if (saleId == null || saleId.isBlank()) {
            DialogUtil.error("Please enter Sale ID first.");
            return;
        }

        if (!DBUtil.exists("SELECT COUNT(*) FROM Sale WHERE SaleID = ?", saleId)) {
            DialogUtil.error("Sale ID does not exist. Save the sale first.");
            return;
        }

        Stage d = new Stage();
        d.setTitle("Add Sale Detail");

        Label info = new Label("Add Sale Detail (by Sale ID)");
        info.getStyleClass().add("crud-title");

        TextField productId = new TextField();
        productId.setPromptText("Product ID");

        TextField qty = new TextField();
        qty.setPromptText("Quantity");

        TextField price = new TextField();
        price.setPromptText("Unit Price");

        Button save = new Button("Save Detail");
        save.getStyleClass().add("btn-action");

        save.setOnAction(e -> {

            if (productId.getText().isBlank() || qty.getText().isBlank() || price.getText().isBlank()) {
                DialogUtil.error("All fields are required.");
                return;
            }

            if (!DBUtil.exists("SELECT COUNT(*) FROM Product WHERE ProductID = ?", productId.getText())) {
                DialogUtil.error("Product ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("""
                    INSERT INTO SaleDetail (SaleID, LineNo, ProductID, Quantity, UnitPrice)
                    VALUES (
                        ?,
                        (SELECT COALESCE(MAX(LineNo), 0) + 1 FROM SaleDetail sd WHERE sd.SaleID = ?),
                        ?,
                        ?,
                        ?
                    )
                    """,
                    saleId,
                    saleId,
                    productId.getText(),
                    qty.getText(),
                    price.getText()
            );

            DBUtil.executeUpdate("""
                    UPDATE Sale s
                    SET s.TotalAmount = (
                        SELECT COALESCE(SUM(sd.Quantity * sd.UnitPrice), 0)
                        FROM SaleDetail sd
                        WHERE sd.SaleID = s.SaleID
                    )
                    WHERE s.SaleID = ?
                    """, saleId);

            DialogUtil.info("Success", "Sale detail added.");
            d.close();
        });

        VBox v = new VBox(10, info, productId, qty, price, save);
        v.setPadding(new Insets(15));
        v.getStyleClass().add("crud-dialog");

        Scene scene = new Scene(v, 320, 320);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.setScene(scene);
        d.show();
    }

    private void openViewDetailsDialog() {

        Stage d = new Stage();
        d.setTitle("All details of a sale using its Sale_ID");

        TextField saleId = new TextField();
        saleId.setPromptText("Sale ID");

        TableView<Object[]> table = new TableView<>();

        Button load = new Button("Load Details");
        load.getStyleClass().add("btn-action");

        load.setOnAction(e -> {

            table.getItems().clear();
            table.getColumns().clear();

            DBUtil.addColumn(table, "Sale ID", 0);
            DBUtil.addColumn(table, "Sale Date", 1);
            DBUtil.addColumn(table, "Total Amount", 2);
            DBUtil.addColumn(table, "Employee ID", 3);
            DBUtil.addColumn(table, "Customer ID", 4);
            DBUtil.addColumn(table, "Warehouse ID", 5);
            DBUtil.addColumn(table, "Line No", 6);
            DBUtil.addColumn(table, "Product ID", 7);
            DBUtil.addColumn(table, "Quantity", 8);
            DBUtil.addColumn(table, "Unit Price", 9);
            DBUtil.addColumn(table, "Line Total", 10);

            DBUtil.runPreparedQuery("""
                    SELECT s.SaleID,
                           s.SaleDate,
                           s.TotalAmount,
                           s.EmployeeID,
                           s.CustomerID,
                           s.WarehouseID,
                           sd.LineNo,
                           sd.ProductID,
                           sd.Quantity,
                           sd.UnitPrice,
                           (sd.Quantity * sd.UnitPrice) AS LineTotal
                    FROM Sale s
                    JOIN SaleDetail sd ON sd.SaleID = s.SaleID
                    WHERE s.SaleID = ?
                    ORDER BY sd.LineNo
                    """, table, 11, saleId.getText());
        });

        VBox v = new VBox(10, new Label("All details of a sale using its Sale_ID"), saleId, load, table);
        v.setPadding(new Insets(15));

        Scene scene = new Scene(v, 760, 450);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.setScene(scene);
        d.show();
    }

    private void openDeleteDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Delete Sale");

        Label info = new Label("Delete by Sale ID");
        info.getStyleClass().add("crud-title");

        TextField id = new TextField();
        id.setPromptText("Sale ID");

        Button del = new Button("Delete");
        del.getStyleClass().add("btn-delete");

        del.setOnAction(e -> {

            if (!DBUtil.exists("SELECT COUNT(*) FROM Sale WHERE SaleID = ?", id.getText())) {
                DialogUtil.error("Sale ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("DELETE FROM Sale WHERE SaleID = ?", id.getText());
            loadAllSales(table);

            DialogUtil.info("Success", "Sale deleted successfully.");
            d.close();
        });

        VBox v = new VBox(10, info, id, del);
        v.setPadding(new Insets(15));
        v.getStyleClass().add("crud-dialog");

        Scene scene = new Scene(v, 300, 190);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.setScene(scene);
        d.show();
    }

    private void openSearchDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Search Sale");

        Label info = new Label("Search by Sale ID OR Customer ID");
        info.getStyleClass().add("crud-title");

        TextField key = new TextField();
        key.setPromptText("Sale ID or Customer ID");

        Button search = new Button("Search");
        search.getStyleClass().add("btn-action");

        search.setOnAction(e -> {

            table.getItems().clear();
            table.getColumns().clear();

            DBUtil.addColumn(table, "Sale ID", 0);
            DBUtil.addColumn(table, "Date", 1);
            DBUtil.addColumn(table, "Total", 2);
            DBUtil.addColumn(table, "Customer ID", 3);
            DBUtil.addColumn(table, "Warehouse ID", 4);

            DBUtil.runPreparedQuery("""
                    SELECT SaleID, SaleDate, TotalAmount, CustomerID, WarehouseID
                    FROM Sale
                    WHERE CAST(SaleID AS CHAR) LIKE ?
                       OR CAST(CustomerID AS CHAR) LIKE ?
                    """, table, 5,
                    "%" + key.getText() + "%",
                    "%" + key.getText() + "%");

            if (table.getItems().isEmpty()) {
                DialogUtil.info("Not Found", "No sales match your search.");
            }

            d.close();
        });

        VBox v = new VBox(10, info, key, search);
        v.setPadding(new Insets(15));
        v.getStyleClass().add("crud-dialog");

        Scene scene = new Scene(v, 360, 340);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());
        d.setScene(scene);
        d.show();
    }
}
