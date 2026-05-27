package com.sms.ui;

import com.sms.dao.CourseDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Course;
import com.sms.model.Student;
import com.sms.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class StudentFormDialog extends JDialog {
    private final JTextField txtName;
    private final JTextField txtEmail;
    private final JTextField txtPhone;
    private final JTextField txtDob;
    private final JComboBox<Course> comboCourse;
    private final JButton btnSave;
    private final JButton btnCancel;
    private final Student editingStudent;
    private final StudentDAO studentDAO;
    private final CourseDAO courseDAO;

    public StudentFormDialog(Frame parent, Student student) {
        super(parent, student == null ? "Add Student" : "Edit Student", true);
        editingStudent = student;
        studentDAO = new StudentDAO();
        courseDAO = new CourseDAO();

        setSize(400, 350);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout(10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 10, 22));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 6, 7, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtName = new JTextField(20);
        txtEmail = new JTextField(20);
        txtPhone = new JTextField(20);
        txtDob = new JTextField(20);
        txtDob.setToolTipText("YYYY-MM-DD");
        comboCourse = new JComboBox<>(new DefaultComboBoxModel<>());

        addFormRow(formPanel, gbc, 0, "Name", txtName);
        addFormRow(formPanel, gbc, 1, "Email", txtEmail);
        addFormRow(formPanel, gbc, 2, "Phone", txtPhone);
        addFormRow(formPanel, gbc, 3, "DOB", txtDob);
        addFormRow(formPanel, gbc, 4, "Course", comboCourse);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnSave = new JButton("Save");
        btnCancel = new JButton("Cancel");
        buttonPanel.add(btnSave);
        buttonPanel.add(btnCancel);

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        if (editingStudent != null) {
            txtName.setText(editingStudent.getFullName());
            txtEmail.setText(editingStudent.getEmail());
            txtPhone.setText(editingStudent.getPhone());
            txtDob.setText(editingStudent.getDob());
        }

        btnSave.addActionListener(e -> saveStudent());
        btnCancel.addActionListener(e -> dispose());

        loadCourses();
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, java.awt.Component field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        panel.add(field, gbc);
    }

    private void loadCourses() {
        setLoading(true);

        SwingWorker<List<Course>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Course> doInBackground() {
                return courseDAO.getAllCourses();
            }

            @Override
            protected void done() {
                try {
                    List<Course> courses = get();
                    DefaultComboBoxModel<Course> model = (DefaultComboBoxModel<Course>) comboCourse.getModel();
                    model.removeAllElements();

                    for (Course course : courses) {
                        model.addElement(course);
                    }

                    if (editingStudent != null) {
                        selectCourse(editingStudent.getCourseId());
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            StudentFormDialog.this,
                            "Unable to load courses.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                } finally {
                    setLoading(false);
                }
            }
        };

        worker.execute();
    }

    private void saveStudent() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String phone = txtPhone.getText().trim();
        String dob = txtDob.getText().trim();
        Course selectedCourse = (Course) comboCourse.getSelectedItem();

        if (!Validator.isNotEmpty(name) || !Validator.isNotEmpty(email)) {
            JOptionPane.showMessageDialog(this, "Name and email are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!Validator.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!Validator.isValidPhone(phone)) {
            JOptionPane.showMessageDialog(this, "Please enter a valid phone number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (selectedCourse == null) {
            JOptionPane.showMessageDialog(this, "Please select a course.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int studentId = editingStudent == null ? 0 : editingStudent.getStudentId();
        Student student = new Student(
                studentId,
                name,
                email,
                phone.isEmpty() ? null : phone,
                dob.isEmpty() ? null : dob,
                selectedCourse.getCourseId(),
                selectedCourse.getCourseName(),
                editingStudent == null ? null : editingStudent.getEnrolledAt()
        );

        setLoading(true);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                if (editingStudent == null) {
                    return studentDAO.addStudent(student);
                }
                return studentDAO.updateStudent(student);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    if (Boolean.TRUE.equals(get())) {
                        JOptionPane.showMessageDialog(
                                StudentFormDialog.this,
                                editingStudent == null ? "Student added successfully." : "Student updated successfully."
                        );
                        dispose();
                    } else {
                        JOptionPane.showMessageDialog(
                                StudentFormDialog.this,
                                "Unable to save student.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            StudentFormDialog.this,
                            "Unable to save student.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void selectCourse(int courseId) {
        for (int i = 0; i < comboCourse.getItemCount(); i++) {
            Course course = comboCourse.getItemAt(i);
            if (course.getCourseId() == courseId) {
                comboCourse.setSelectedIndex(i);
                return;
            }
        }
    }

    private void setLoading(boolean loading) {
        setCursor(loading ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        btnSave.setEnabled(!loading);
        btnCancel.setEnabled(!loading);
        comboCourse.setEnabled(!loading);
    }
}
