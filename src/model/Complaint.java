package model;

public class Complaint {

    private int complaintId;
    private int studentId;
    private String message;
    private String status;
    private String date;

    // Constructor (without ID)
    public Complaint(int studentId, String message) {
        this.studentId = studentId;
        this.message = message;
    }

    // Constructor (with ID)
    public Complaint(int complaintId, int studentId, String message, String status, String date) {
        this.complaintId = complaintId;
        this.studentId = studentId;
        this.message = message;
        this.status = status;
        this.date = date;
    }

    // Getters & Setters
    public int getComplaintId() {
        return complaintId;
    }

    public void setComplaintId(int complaintId) {
        this.complaintId = complaintId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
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