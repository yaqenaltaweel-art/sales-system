package com.example.datab;


public class CustomerModel {
    private int customerID;
    private String name;

    public CustomerModel(int customerID, String name) {
        this.customerID = customerID;
        this.name = name;
    }

    public int getCustomerID() {
        return customerID;
    }

    public String getName() {
        return name;
    }
}
