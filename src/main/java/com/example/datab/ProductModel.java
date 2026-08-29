package com.example.datab;

public class ProductModel {
    private int productID;
    private String name;
    private double price;

    public ProductModel(int productID, String name, double price) {
        this.productID = productID;
        this.name = name;
        this.price = price;
    }

    public int getProductID() {
        return productID;
    }

    public String getName() {
        return name;
    }

    public double getPrice() {
        return price;
    }
}
