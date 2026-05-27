package com.sms.dao;

import com.sms.db.DBConnection;
import com.sms.model.Student;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {
    public List<Student> getAllStudents(String search) {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT s.student_id, s.full_name, s.email, s.phone, s.dob, "
                + "s.course_id, c.course_name, s.enrolled_at "
                + "FROM students s "
                + "LEFT JOIN courses c ON s.course_id = c.course_id";

        boolean hasSearch = search != null && !search.trim().isEmpty();
        if (hasSearch) {
            sql += " WHERE s.full_name LIKE ? OR CAST(s.student_id AS CHAR) LIKE ?";
        }
        sql += " ORDER BY s.student_id";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);

            if (hasSearch) {
                String searchValue = "%" + search + "%";
                preparedStatement.setString(1, searchValue);
                preparedStatement.setString(2, searchValue);
            }

            ResultSet resultSet = preparedStatement.executeQuery();
            while (resultSet.next()) {
                students.add(mapStudent(resultSet));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return new ArrayList<>();
        }

        return students;
    }

    public Student getStudentById(int studentId) {
        String sql = "SELECT s.student_id, s.full_name, s.email, s.phone, s.dob, "
                + "s.course_id, c.course_name, s.enrolled_at "
                + "FROM students s "
                + "LEFT JOIN courses c ON s.course_id = c.course_id "
                + "WHERE s.student_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()) {
                return mapStudent(resultSet);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    public boolean addStudent(Student s) {
        String sql = "INSERT INTO students (full_name, email, phone, dob, course_id) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, s.getFullName());
            preparedStatement.setString(2, s.getEmail());
            preparedStatement.setString(3, s.getPhone());
            preparedStatement.setString(4, s.getDob());
            preparedStatement.setInt(5, s.getCourseId());

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateStudent(Student s) {
        String sql = "UPDATE students SET full_name=?, email=?, phone=?, dob=?, course_id=? WHERE student_id=?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setString(1, s.getFullName());
            preparedStatement.setString(2, s.getEmail());
            preparedStatement.setString(3, s.getPhone());
            preparedStatement.setString(4, s.getDob());
            preparedStatement.setInt(5, s.getCourseId());
            preparedStatement.setInt(6, s.getStudentId());

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteStudent(int studentId) {
        String sql = "DELETE FROM students WHERE student_id = ?";

        try {
            Connection connection = DBConnection.getConnection();
            PreparedStatement preparedStatement = connection.prepareStatement(sql);
            preparedStatement.setInt(1, studentId);

            return preparedStatement.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    private Student mapStudent(ResultSet resultSet) throws SQLException {
        return new Student(
                resultSet.getInt("student_id"),
                resultSet.getString("full_name"),
                resultSet.getString("email"),
                resultSet.getString("phone"),
                resultSet.getString("dob"),
                resultSet.getInt("course_id"),
                resultSet.getString("course_name"),
                resultSet.getString("enrolled_at")
        );
    }
}
