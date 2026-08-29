package com.example.datab;

public class BranchModel {
    private int branchID;
    private String address;

    public BranchModel(int branchID, String address) {
        this.branchID = branchID;
        this.address = address;
    }

    public int getBranchID() {
        return branchID;
    }

    public String getAddress() {
        return address;
    }
}

