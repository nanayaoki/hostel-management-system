package model;

public class Fee {

    private int feeId;
    private int studentId;
    private double amount;
    private String status;
    private String date;

    // Constructor (without ID)
    public Fee(int studentId, double amount, String status) {
        this.studentId = studentId;
        this.amount = amount;
        this.status = status;
    }

    // Constructor (with ID)
    public Fee(int feeId, int studentId, double amount, String status, String date) {
        this.feeId = feeId;
        this.studentId = studentId;
        this.amount = amount;
        this.status = status;
        this.date = date;
    }

    // Getters & Setters
    public int getFeeId() {
        return feeId;
    }

    public void setFeeId(int feeId) {
        this.feeId = feeId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }
}