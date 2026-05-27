package com.sms.dao;

import com.sms.db.DBConnection;
import com.sms.model.Grade;
import com.sms.util.GradeCalculator;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class GradeDAO {
    public List<Grade> getGradesByStudent(int studentId) {
        List<Grade> grades = new ArrayList<>();
        String sql = "SELECT * FROM grades WHERE student_id = ? ORDER BY semester, subject";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);

            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Grade grade = new Grade(
                        resultSet.getInt("grade_id"),
                        resultSet.getInt("student_id"),
                        resultSet.getString("subject"),
                        resultSet.getDouble("marks"),
                        resultSet.getInt("semester")
                );
                grades.add(grade);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }

        return grades;
    }

    public double getGPA(int studentId) {
        String sql = "SELECT AVG(marks) FROM grades WHERE student_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                double avgMarks = resultSet.getDouble(1);
                if (resultSet.wasNull()) {
                    return 0.0;
                }
                return GradeCalculator.calculateGPA(avgMarks);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    public boolean addGrade(Grade g) {
        String sql = "INSERT INTO grades (student_id, subject, marks, semester) VALUES (?, ?, ?, ?)";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, g.getStudentId());
            preparedStatement.setString(2, g.getSubject());
            preparedStatement.setDouble(3, g.getMarks());
            preparedStatement.setInt(4, g.getSemester());

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteGrade(int gradeId) {
        String sql = "DELETE FROM grades WHERE grade_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, gradeId);

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
