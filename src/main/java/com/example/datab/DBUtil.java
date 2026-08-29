package com.example.datab;


import javafx.beans.property.SimpleObjectProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DBUtil {

    // ================= TABLE COLUMN =================
    public static void addColumn(TableView<Object[]> table, String title, int index) {
        TableColumn<Object[], Object> col = new TableColumn<>(title);
        col.setCellValueFactory(d -> new SimpleObjectProperty<>(d.getValue()[index]));
        table.getColumns().add(col);
    }

    // ================= SIMPLE SELECT =================
    public static void runQuery(String sql, TableView<Object[]> table, int cols) {

        ObservableList<Object[]> data = FXCollections.observableArrayList();

        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                data.add(row);
            }

            table.setItems(data);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= PREPARED SELECT (SEARCH) =================
    public static void runPreparedQuery(String sql, TableView<Object[]> table, int cols, String... params) {

        ObservableList<Object[]> data = FXCollections.observableArrayList();

        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }

            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Object[] row = new Object[cols];
                for (int i = 0; i < cols; i++) {
                    row[i] = rs.getObject(i + 1);
                }
                data.add(row);
            }

            table.setItems(data);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= INSERT / UPDATE / DELETE =================
    public static void executeUpdate(String sql, String... params) {

        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            for (int i = 0; i < params.length; i++) {
                ps.setString(i + 1, params[i]);
            }

            ps.executeUpdate();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ================= EXISTS CHECK =================
    public static boolean exists(String sql, String param) {

        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, param);
            ResultSet rs = ps.executeQuery();
            rs.next();
            return rs.getInt(1) > 0;

        } catch (Exception e) {
            return false;
        }
    }
}

