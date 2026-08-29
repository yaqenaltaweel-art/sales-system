package com.example.datab;



import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class BranchTab {

    public Tab getTab() {

        ComboBox<String> combo = new ComboBox<>();
        combo.getItems().addAll(
                "Retrieve details of all branches with their locations",
                "Retrieve all employees who work in each branch",
                "Retrieve the total number of employees in each branch",
                "Branches that have more than five employees",
                "Names of all branch managers",
                "Total sales amount for each branch"
        );
        combo.setValue("Retrieve details of all branches with their locations");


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

        Tab tab = new Tab("Branches");
        tab.setClosable(false);
        tab.setContent(layout);
        return tab;
    }

    // ================= QUERIES =================
    private void loadQuery(String q, TableView<Object[]> table) {

        table.getColumns().clear();

        if (q.equals("Retrieve details of all branches with their locations")) {
            DBUtil.addColumn(table, "Branch ID", 0);
            DBUtil.addColumn(table, "Address", 1);
            DBUtil.runQuery("SELECT BranchID, Address FROM Branch", table, 2);
        }

        else if (q.equals("Retrieve all employees who work in each branch")) {
            DBUtil.addColumn(table, "Employee", 0);
            DBUtil.addColumn(table, "Branch", 1);
            DBUtil.runQuery("""
				SELECT e.Name, b.Address
				FROM Employee e
				JOIN Branch b ON e.BranchID = b.BranchID
				""", table, 2);
        }

        else if (q.equals("Retrieve the total number of employees in each branch")) {
            DBUtil.addColumn(table, "Branch", 0);
            DBUtil.addColumn(table, "Total Employees", 1);
            DBUtil.runQuery("""
				SELECT b.Address, COUNT(e.EmployeeID)
				FROM Branch b
				LEFT JOIN Employee e ON b.BranchID = e.BranchID
				GROUP BY b.Address
				""", table, 2);
        }

        else if (q.equals("Branches that have more than five employees")) {
            DBUtil.addColumn(table, "Branch ID", 0);
            DBUtil.addColumn(table, "Address", 1);
            DBUtil.addColumn(table, "Employees", 2);
            DBUtil.runQuery("""
				SELECT b.BranchID, b.Address, COUNT(e.EmployeeID)
				FROM Branch b
				JOIN Employee e ON e.BranchID = b.BranchID
				GROUP BY b.BranchID, b.Address
				HAVING COUNT(e.EmployeeID) > 5
				ORDER BY COUNT(e.EmployeeID) DESC
				""", table, 3);
        }

        else if (q.equals("Names of all branch managers")) {
            DBUtil.addColumn(table, "Employee ID", 0);
            DBUtil.addColumn(table, "Manager Name", 1);
            DBUtil.addColumn(table, "Branch ID", 2);
            DBUtil.addColumn(table, "Branch Address", 3);
            DBUtil.runQuery("""
				SELECT e.EmployeeID, e.Name, b.BranchID, b.Address
				FROM Employee e
				JOIN Branch b ON b.BranchID = e.BranchID
				WHERE LOWER(e.Role) = 'manager'
				ORDER BY b.BranchID
				""", table, 4);
        }

        else {
            DBUtil.addColumn(table, "Branch ID", 0);
            DBUtil.addColumn(table, "Address", 1);
            DBUtil.addColumn(table, "Total Sales", 2);
            DBUtil.runQuery("""
				SELECT b.BranchID, b.Address, COALESCE(SUM(s.TotalAmount), 0)
				FROM Branch b
				LEFT JOIN Sale s ON s.BranchID = b.BranchID
				GROUP BY b.BranchID, b.Address
				ORDER BY COALESCE(SUM(s.TotalAmount), 0) DESC
				""", table, 3);
        }
    }


    // ================= ADD =================
    private void openAddDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Add Branch");

        TextField id = new TextField();
        id.setPromptText("Branch ID");

        TextField address = new TextField();
        address.setPromptText("Address");

        Button save = new Button("Save");

        save.setOnAction(e -> {

            if (id.getText().isBlank() || address.getText().isBlank()) {
                DialogUtil.error("All fields are required.");
                return;
            }

            try {
                Integer.parseInt(id.getText());
            } catch (NumberFormatException ex) {
                DialogUtil.error("Branch ID must be a number.");
                return;
            }

            if (branchExists(id.getText())) {
                DialogUtil.error("Branch ID already exists.");
                return;
            }

            DBUtil.executeUpdate("INSERT INTO Branch (BranchID, Address) VALUES (?, ?)", id.getText(),
                    address.getText());

            loadQuery("Q1: All Branches", table);
            DialogUtil.info("Success", "Branch added successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Add New Branch"), id, address, save);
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
        d.setTitle("Update Branch");

        TextField id = new TextField();
        id.setPromptText("Branch ID");

        TextField address = new TextField();
        address.setPromptText("New Address");

        Button update = new Button("Update");

        update.setOnAction(e -> {

            if (id.getText().isBlank() || address.getText().isBlank()) {
                DialogUtil.error("All fields are required.");
                return;
            }

            if (!branchExists(id.getText())) {
                DialogUtil.error("Branch ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("UPDATE Branch SET Address=? WHERE BranchID=?", address.getText(), id.getText());

            loadQuery("Q1: All Branches", table);
            DialogUtil.info("Success", "Branch updated successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Update Branch"), id, address, update);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 280, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");

    }

    // ================= DELETE =================
    private void openDeleteDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Delete Branch");

        TextField id = new TextField();
        id.setPromptText("Branch ID");

        Button del = new Button("Delete");

        del.setOnAction(e -> {

            if (id.getText().isBlank()) {
                DialogUtil.error("Branch ID is required.");
                return;
            }

            if (!branchExists(id.getText())) {
                DialogUtil.error("Branch ID does not exist.");
                return;
            }

            DBUtil.executeUpdate("DELETE FROM Branch WHERE BranchID=?", id.getText());

            loadQuery("Q1: All Branches", table);
            DialogUtil.info("Success", "Branch deleted successfully.");
            d.close();
        });

        VBox v = new VBox(10, new Label("Delete Branch"), id, del);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 280, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");
    }

    // ================= SEARCH =================
    private void openSearchDialog(TableView<Object[]> table) {

        Stage d = new Stage();
        d.setTitle("Search Branch");

        TextField key = new TextField();
        key.setPromptText("Address keyword");

        Button search = new Button("Search");

        search.setOnAction(e -> {

            table.getColumns().clear();
            DBUtil.addColumn(table, "Branch ID", 0);
            DBUtil.addColumn(table, "Address", 1);

            ObservableList<Object[]> data = FXCollections.observableArrayList();

            try {
                DBUtil.runQuery("SELECT BranchID, Address FROM Branch WHERE Address LIKE '%" + key.getText() + "%'",
                        table, 2);

                if (table.getItems().isEmpty()) {
                    DialogUtil.info("Not Found", "No branches match your search.");
                }

            } catch (Exception ex) {
                DialogUtil.error("Search failed.");
            }

            d.close();
        });

        VBox v = new VBox(10, new Label("Search Branch by Address"), key, search);
        v.setPadding(new Insets(15));
        Scene scene = new Scene(v, 280, 220);
        d.setScene(scene);
        scene.getStylesheets().add(getClass().getResource("/styles2.css").toExternalForm());

        d.show();
        v.getStyleClass().add("crud-dialog");

    }

    // ================= HELPERS =================
    private boolean branchExists(String id) {
        return DBUtil.exists("SELECT COUNT(*) FROM Branch WHERE BranchID = ?", id);
    }
}

