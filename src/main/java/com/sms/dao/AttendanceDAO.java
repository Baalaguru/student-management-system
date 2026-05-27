package com.sms.dao;

import com.sms.db.DBConnection;
import com.sms.model.Attendance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {
    public List<Attendance> getAttendanceByStudent(int studentId) {
        List<Attendance> attendanceList = new ArrayList<>();
        String sql = "SELECT * FROM attendance WHERE student_id = ? ORDER BY date DESC LIMIT 30";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);

            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                Attendance attendance = new Attendance(
                        resultSet.getInt("att_id"),
                        resultSet.getInt("student_id"),
                        resultSet.getString("date"),
                        resultSet.getString("status")
                );
                attendanceList.add(attendance);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }

        return attendanceList;
    }

    public double getAttendancePercentage(int studentId) {
        String sql = "SELECT COUNT(*) as total, SUM(status='present') as present "
                + "FROM attendance WHERE student_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                int total = resultSet.getInt("total");
                int present = resultSet.getInt("present");

                if (total == 0) {
                    return 0.0;
                }

                return ((double) present / total) * 100;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0.0;
    }

    public boolean markAttendance(int studentId, String date, String status) {
        String sql = "INSERT INTO attendance (student_id, date, status) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status)";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);
            preparedStatement.setString(2, date);
            preparedStatement.setString(3, status);

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}
