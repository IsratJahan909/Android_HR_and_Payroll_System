package com.israt.hrmngt.models;

public class AdvanceSalary {
    private String id;
    private String employeeId;
    private String employeeName;
    private double amount;
    private String requestDate;
    private String status; // e.g., Pending, Approved, Rejected

    public AdvanceSalary() {}

    public AdvanceSalary(String id, String employeeId, String employeeName, double amount, String requestDate, String status) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.amount = amount;
        this.requestDate = requestDate;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }
    public String getRequestDate() { return requestDate; }
    public void setRequestDate(String requestDate) { this.requestDate = requestDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}