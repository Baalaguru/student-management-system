package com.sms.util;

public class GradeCalculator {
    private GradeCalculator() {
    }

    public static String getLetterGrade(double marks) {
        if (marks >= 90) {
            return "A";
        }
        if (marks >= 80) {
            return "B";
        }
        if (marks >= 70) {
            return "C";
        }
        if (marks >= 60) {
            return "D";
        }
        return "F";
    }

    public static double calculateGPA(double avgMarks) {
        if (avgMarks >= 90) {
            return 4.0;
        }
        if (avgMarks >= 80) {
            return 3.5;
        }
        if (avgMarks >= 70) {
            return 3.0;
        }
        if (avgMarks >= 60) {
            return 2.5;
        }
        return 2.0;
    }
}
