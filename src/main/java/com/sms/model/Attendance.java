package com.sms.model;

public class Attendance {
    private int attId;
    private int studentId;
    private String date;
    private String status;

    public Attendance() {
    }

    public Attendance(int attId, int studentId, String date, String status) {
        this.attId = attId;
        this.studentId = studentId;
        this.date = date;
        this.status = status;
    }

    public int getAttId() {
        return attId;
    }

    public void setAttId(int attId) {
        this.attId = attId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
