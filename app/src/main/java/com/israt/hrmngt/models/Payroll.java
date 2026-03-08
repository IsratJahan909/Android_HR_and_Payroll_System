package com.israt.hrmngt.models;

public class Payroll {
    private String id;
    private String employeeId;
    private String employeeName;
    private double basicSalary;
    private double allowance;
    private double deduction;
    private double netSalary;
    private String paymentDate;
    private String month;

    public Payroll() {}

    public Payroll(String id, String employeeId, String employeeName, double basicSalary, double allowance, double deduction, double netSalary, String paymentDate, String month) {
        this.id = id;
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.basicSalary = basicSalary;
        this.allowance = allowance;
        this.deduction = deduction;
        this.netSalary = netSalary;
        this.paymentDate = paymentDate;
        this.month = month;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getEmployeeId() { return employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }
    public String getEmployeeName() { return employeeName; }
    public void setEmployeeName(String employeeName) { this.employeeName = employeeName; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getAllowance() { return allowance; }
    public void setAllowance(double allowance) { this.allowance = allowance; }
    public double getDeduction() { return deduction; }
    public void setDeduction(double deduction) { this.deduction = deduction; }
    public double getNetSalary() { return netSalary; }
    public void setNetSalary(double netSalary) { this.netSalary = netSalary; }
    public String getPaymentDate() { return paymentDate; }
    public void setPaymentDate(String paymentDate) { this.paymentDate = paymentDate; }
    public String getMonth() { return month; }
    public void setMonth(String month) { this.month = month; }
}