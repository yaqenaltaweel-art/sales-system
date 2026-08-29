package com.example.datab;


public class EmployeeBranchModel {
    private String employeeName;
    private String branch;

    public EmployeeBranchModel(String employeeName, String branch) {
        this.employeeName = employeeName;
        this.branch = branch;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public String getBranch() {
        return branch;
    }
}
