package com.sms.ui;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Window;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.util.List;

public class StudentPanel extends JPanel {
    private static final String SEARCH_HINT = "Search by name or ID...";

    private final JTextField txtSearch;
    private final JButton btnSearch;
    private final JButton btnAdd;
    private final JButton btnRefresh;
    private final JTable studentTable;
    private final DefaultTableModel tableModel;
    private final JButton btnEdit;
    private final JButton btnDelete;
    private final StudentDAO studentDAO;

    public StudentPanel() {
        studentDAO = new StudentDAO();
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(25);
        txtSearch.setToolTipText(SEARCH_HINT);
        installSearchHint();

        btnSearch = new JButton("Search");
        btnAdd = new JButton("+ Add Student");
        btnRefresh = new JButton("Refresh");

        topPanel.add(txtSearch);
        topPanel.add(btnSearch);
        topPanel.add(btnAdd);
        topPanel.add(btnRefresh);

        tableModel = new DefaultTableModel(new Object[]{"ID", "Full Name", "Email", "Phone", "Course", "Enrolled"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setFillsViewportHeight(true);

        JScrollPane scrollPane = new JScrollPane(studentTable);

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnEdit = new JButton("Edit");
        btnDelete = new JButton("Delete");
        bottomPanel.add(btnEdit);
        bottomPanel.add(btnDelete);

        add(topPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> loadStudents(getSearchText()));
        btnRefresh.addActionListener(e -> {
            showSearchHint();
            loadStudents(null);
        });
        btnAdd.addActionListener(e -> openStudentDialog(null));
        btnEdit.addActionListener(e -> editSelectedStudent());
        btnDelete.addActionListener(e -> deleteSelectedStudent());

        loadStudents(null);
    }

    public void loadStudents(String search) {
        setLoading(true);

        SwingWorker<List<Student>, Void> worker = new SwingWorker<>() {
            @Override
            protected List<Student> doInBackground() {
                return studentDAO.getAllStudents(search);
            }

            @Override
            protected void done() {
                try {
                    List<Student> students = get();
                    tableModel.setRowCount(0);

                    for (Student student : students) {
                        tableModel.addRow(new Object[]{
                                student.getStudentId(),
                                student.getFullName(),
                                student.getEmail(),
                                student.getPhone(),
                                student.getCourseName(),
                                student.getEnrolledAt()
                        });
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            StudentPanel.this,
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

    private void editSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to edit.");
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) tableModel.getValueAt(modelRow, 0);
        setLoading(true);

        SwingWorker<Student, Void> worker = new SwingWorker<>() {
            @Override
            protected Student doInBackground() {
                return studentDAO.getStudentById(studentId);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    Student student = get();
                    if (student != null) {
                        openStudentDialog(student);
                    } else {
                        JOptionPane.showMessageDialog(
                                StudentPanel.this,
                                "Student not found.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            StudentPanel.this,
                            "Unable to load selected student.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete.");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to delete this student?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        int modelRow = studentTable.convertRowIndexToModel(selectedRow);
        int studentId = (int) tableModel.getValueAt(modelRow, 0);
        setLoading(true);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return studentDAO.deleteStudent(studentId);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    if (Boolean.TRUE.equals(get())) {
                        JOptionPane.showMessageDialog(StudentPanel.this, "Student deleted successfully.");
                        loadStudents(getSearchText());
                    } else {
                        JOptionPane.showMessageDialog(
                                StudentPanel.this,
                                "Unable to delete student.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            StudentPanel.this,
                            "Unable to delete student.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void openStudentDialog(Student student) {
        Window window = SwingUtilities.getWindowAncestor(this);
        Frame parent = window instanceof Frame ? (Frame) window : null;
        StudentFormDialog dialog = new StudentFormDialog(parent, student);
        dialog.setVisible(true);
        loadStudents(getSearchText());
    }

    private void setLoading(boolean loading) {
        setCursor(loading ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        btnSearch.setEnabled(!loading);
        btnAdd.setEnabled(!loading);
        btnRefresh.setEnabled(!loading);
        btnEdit.setEnabled(!loading);
        btnDelete.setEnabled(!loading);
    }

    private String getSearchText() {
        String search = txtSearch.getText().trim();
        if (SEARCH_HINT.equals(search)) {
            return null;
        }
        return search.isEmpty() ? null : search;
    }

    private void installSearchHint() {
        showSearchHint();

        txtSearch.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (SEARCH_HINT.equals(txtSearch.getText())) {
                    txtSearch.setText("");
                    txtSearch.setForeground(Color.BLACK);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (txtSearch.getText().trim().isEmpty()) {
                    showSearchHint();
                }
            }
        });
    }

    private void showSearchHint() {
        txtSearch.setText(SEARCH_HINT);
        txtSearch.setForeground(Color.GRAY);
    }
}
