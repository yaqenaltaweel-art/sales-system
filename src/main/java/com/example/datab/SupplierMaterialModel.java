package com.example.datab;

public class SupplierMaterialModel {

    private int supplierID;
    private String supplierName;
    private String materialName;
    private int quantity;

    public SupplierMaterialModel(int supplierID, String supplierName, String materialName, int quantity) {
        this.supplierID = supplierID;
        this.supplierName = supplierName;
        this.materialName = materialName;
        this.quantity = quantity;
    }

    public int getSupplierID() {
        return supplierID;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getMaterialName() {
        return materialName;
    }

    public int getQuantity() {
        return quantity;
    }
}

