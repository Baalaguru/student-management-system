package com.sms.util;

public class Validator {
    private Validator() {
    }

    public static boolean isNotEmpty(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && (phone.trim().isEmpty() || phone.matches("^[0-9]{10,15}$"));
    }

    public static boolean isValidMarks(String marks) {
        try {
            double parsedMarks = Double.parseDouble(marks);
            return parsedMarks >= 0 && parsedMarks <= 100;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
