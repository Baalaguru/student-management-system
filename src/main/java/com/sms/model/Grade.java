package com.sms.model;

public class Grade {
    private int gradeId;
    private int studentId;
    private String subject;
    private double marks;
    private int semester;

    public Grade() {
    }

    public Grade(int gradeId, int studentId, String subject, double marks, int semester) {
        this.gradeId = gradeId;
        this.studentId = studentId;
        this.subject = subject;
        this.marks = marks;
        this.semester = semester;
    }

    public int getGradeId() {
        return gradeId;
    }

    public void setGradeId(int gradeId) {
        this.gradeId = gradeId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public double getMarks() {
        return marks;
    }

    public void setMarks(double marks) {
        this.marks = marks;
    }

    public int getSemester() {
        return semester;
    }

    public void setSemester(int semester) {
        this.semester = semester;
    }
}
