package com.sms.ui;

import com.sms.dao.GradeDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Grade;
import com.sms.model.Student;
import com.sms.util.GradeCalculator;
import com.sms.util.Validator;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;

public class GradePanel extends JPanel {
    private static final String SUBJECT_HINT = "Subject name";
    private static final String MARKS_HINT = "Marks 0-100";

    private final JComboBox<Student> comboStudents;
    private final JButton btnLoadGrades;
    private final JLabel lblGPA;
    private final JTable gradeTable;
    private final DefaultTableModel tableModel;
    private final JTextField txtSubject;
    private final JTextField txtMarks;
    private final JComboBox<Integer> comboSemester;
    private final JButton btnAddGrade;
    private final JButton btnDeleteGrade;
    private final StudentDAO studentDAO;
    private final GradeDAO gradeDAO;

    public GradePanel() {
        studentDAO = new StudentDAO();
        gradeDAO = new GradeDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Student:"));

        comboStudents = new JComboBox<>(new DefaultComboBoxModel<>());
        comboStudents.setRenderer(createStudentRenderer());
        topPanel.add(comboStudents);

        btnLoadGrades = new JButton("Load Grades");
        topPanel.add(btnLoadGrades);

        lblGPA = new JLabel("GPA: --");
        topPanel.add(lblGPA);

        tableModel = new DefaultTableModel(
                new Object[]{"Grade ID", "Subject", "Marks", "Semester", "Letter Grade"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        gradeTable = new JTable(tableModel);
        gradeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        gradeTable.setFillsViewportHeight(true);
        JScrollPane scrollPane = new JScrollPane(gradeTable);

        JPanel bottomPanel = new JPanel(new GridLayout(1, 5, 8, 0));
        txtSubject = new JTextField();
        txtMarks = new JTextField();
        installPlaceholder(txtSubject, SUBJECT_HINT);
        installPlaceholder(txtMarks, MARKS_HINT);

        comboSemester = new JComboBox<>();
        for (int semester = 1; semester <= 8; semester++) {
            comboSemester.addItem(semester);
        }

        btnAddGrade = new JButton("Add Grade");
        btnDeleteGrade = new JButton("Delete Selected");

        bottomPanel.add(txtSubject);
        bottomPanel.add(txtMarks);
        bottomPanel.add(comboSemester);
        bottomPanel.add(btnAddGrade);
        bottomPanel.add(btnDeleteGrade);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnLoadGrades.addActionListener(e -> loadGrades());
        btnAddGrade.addActionListener(e -> addGrade());
        btnDeleteGrade.addActionListener(e -> deleteSelectedGrade());

        loadStudents();
    }

    private void loadStudents() {
        setLoading(true);

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() {
                return studentDAO.getAllStudents(null);
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    DefaultComboBoxModel<Student> model = (DefaultComboBoxModel<Student>) comboStudents.getModel();
                    model.removeAllElements();

                    for (Student student : students) {
                        model.addElement(student);
                    }

                    if (model.getSize() > 0) {
                        comboStudents.setSelectedIndex(0);
                        loadGrades();
                    } else {
                        tableModel.setRowCount(0);
                        lblGPA.setText("GPA: --");
                        lblGPA.setForeground(Color.BLACK);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            GradePanel.this,
                            "Unable to load students.",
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

    private void loadGrades() {
        Student selectedStudent = (Student) comboStudents.getSelectedItem();
        if (selectedStudent == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return;
        }

        int studentId = selectedStudent.getStudentId();
        setLoading(true);

        SwingWorker<GradeLoadResult, Void> worker = new SwingWorker<>() {
            @Override
            protected GradeLoadResult doInBackground() {
                List<Grade> grades = gradeDAO.getGradesByStudent(studentId);
                double gpa = gradeDAO.getGPA(studentId);
                return new GradeLoadResult(grades, gpa);
            }

            @Override
            protected void done() {
                try {
                    GradeLoadResult result = get();
                    tableModel.setRowCount(0);

                    for (Grade grade : result.grades()) {
                        double marks = grade.getMarks();
                        tableModel.addRow(new Object[]{
                                grade.getGradeId(),
                                grade.getSubject(),
                                marks,
                                grade.getSemester(),
                                GradeCalculator.getLetterGrade(marks)
                        });
                    }

                    updateGpaLabel(result.gpa());
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            GradePanel.this,
                            "Unable to load grades.",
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

    private void addGrade() {
        Student selectedStudent = (Student) comboStudents.getSelectedItem();
        if (selectedStudent == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return;
        }

        String subject = getFieldText(txtSubject, SUBJECT_HINT);
        String marksText = getFieldText(txtMarks, MARKS_HINT);

        if (!Validator.isNotEmpty(subject)) {
            JOptionPane.showMessageDialog(this, "Subject is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!Validator.isValidMarks(marksText)) {
            JOptionPane.showMessageDialog(this, "Marks must be between 0 and 100.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double marks = Double.parseDouble(marksText);
        int semester = (Integer) comboSemester.getSelectedItem();
        Grade grade = new Grade(0, selectedStudent.getStudentId(), subject, marks, semester);
        setLoading(true);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return gradeDAO.addGrade(grade);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    if (Boolean.TRUE.equals(get())) {
                        showPlaceholder(txtSubject, SUBJECT_HINT);
                        showPlaceholder(txtMarks, MARKS_HINT);
                        loadGrades();
                    } else {
                        JOptionPane.showMessageDialog(
                                GradePanel.this,
                                "Unable to add grade.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            GradePanel.this,
                            "Unable to add grade.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void deleteSelectedGrade() {
        int selectedRow = gradeTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a grade to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete this grade?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = gradeTable.convertRowIndexToModel(selectedRow);
        int gradeId = (int) tableModel.getValueAt(modelRow, 0);
        setLoading(true);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return gradeDAO.deleteGrade(gradeId);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    if (Boolean.TRUE.equals(get())) {
                        loadGrades();
                    } else {
                        JOptionPane.showMessageDialog(
                                GradePanel.this,
                                "Unable to delete grade.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            GradePanel.this,
                            "Unable to delete grade.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private ListCellRenderer<? super Student> createStudentRenderer() {
        return (list, value, index, isSelected, cellHasFocus) -> {
            JLabel label = new JLabel();
            label.setOpaque(true);

            if (value != null) {
                label.setText(value.getStudentId() + " - " + value.getFullName());
            }

            if (isSelected) {
                label.setBackground(list.getSelectionBackground());
                label.setForeground(list.getSelectionForeground());
            } else {
                label.setBackground(list.getBackground());
                label.setForeground(list.getForeground());
            }

            return label;
        };
    }

    private void updateGpaLabel(double gpa) {
        lblGPA.setText(String.format("GPA: %.1f / 4.0", gpa));

        if (gpa >= 3.0) {
            lblGPA.setForeground(new Color(0, 128, 0));
        } else if (gpa >= 2.0) {
            lblGPA.setForeground(Color.ORANGE.darker());
        } else {
            lblGPA.setForeground(Color.RED);
        }
    }

    private void setLoading(boolean loading) {
        setCursor(loading ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        comboStudents.setEnabled(!loading);
        btnLoadGrades.setEnabled(!loading);
        btnAddGrade.setEnabled(!loading);
        btnDeleteGrade.setEnabled(!loading);
    }

    private void installPlaceholder(JTextField field, String placeholder) {
        showPlaceholder(field, placeholder);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (placeholder.equals(field.getText())) {
                    field.setText("");
                    field.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    showPlaceholder(field, placeholder);
                }
            }
        });
    }

    private void showPlaceholder(JTextField field, String placeholder) {
        field.setText(placeholder);
        field.setForeground(Color.GRAY);
    }

    private String getFieldText(JTextField field, String placeholder) {
        String value = field.getText().trim();
        return placeholder.equals(value) ? "" : value;
    }

    private record GradeLoadResult(List<Grade> grades, double gpa) {
    }
}
