package com.sms.ui;

import com.sms.dao.AttendanceDAO;
import com.sms.dao.StudentDAO;
import com.sms.model.Attendance;
import com.sms.model.Student;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListCellRenderer;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.util.List;

public class AttendancePanel extends JPanel {
    private final JComboBox<Student> comboStudents;
    private final JTextField txtDate;
    private final JRadioButton rbPresent;
    private final JRadioButton rbAbsent;
    private final JRadioButton rbLate;
    private final JButton btnMark;
    private final JButton btnLoad;
    private final JLabel lblTotal;
    private final JLabel lblPresent;
    private final JLabel lblAbsent;
    private final JLabel lblPercentage;
    private final JProgressBar pbAttendance;
    private final JTable attTable;
    private final DefaultTableModel tableModel;
    private final StudentDAO studentDAO;
    private final AttendanceDAO attendanceDAO;

    public AttendancePanel() {
        studentDAO = new StudentDAO();
        attendanceDAO = new AttendanceDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Student:"));

        comboStudents = new JComboBox<>(new DefaultComboBoxModel<>());
        comboStudents.setRenderer(createStudentRenderer());
        topPanel.add(comboStudents);

        topPanel.add(new JLabel("Date:"));
        txtDate = new JTextField(LocalDate.now().toString(), 10);
        topPanel.add(txtDate);

        topPanel.add(new JLabel("Status:"));
        rbPresent = new JRadioButton("Present", true);
        rbAbsent = new JRadioButton("Absent");
        rbLate = new JRadioButton("Late");

        ButtonGroup statusGroup = new ButtonGroup();
        statusGroup.add(rbPresent);
        statusGroup.add(rbAbsent);
        statusGroup.add(rbLate);

        topPanel.add(rbPresent);
        topPanel.add(rbAbsent);
        topPanel.add(rbLate);

        btnMark = new JButton("Mark Attendance");
        btnLoad = new JButton("Load History");
        topPanel.add(btnMark);
        topPanel.add(btnLoad);

        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 5));
        lblTotal = new JLabel("Total: --");
        lblPresent = new JLabel("Present: --");
        lblAbsent = new JLabel("Absent: --");
        lblPercentage = new JLabel("Attendance: --%");
        lblPercentage.setFont(new Font("SansSerif", Font.BOLD, 14));

        pbAttendance = new JProgressBar(0, 100);
        pbAttendance.setStringPainted(true);
        pbAttendance.setValue(0);
        pbAttendance.setString("--%");

        statsPanel.add(lblTotal);
        statsPanel.add(lblPresent);
        statsPanel.add(lblAbsent);
        statsPanel.add(lblPercentage);
        statsPanel.add(pbAttendance);

        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topPanel, BorderLayout.NORTH);
        northPanel.add(statsPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new Object[]{"Date", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attTable = new JTable(tableModel) {
            @Override
            public Component prepareRenderer(javax.swing.table.TableCellRenderer renderer, int row, int column) {
                Component component = super.prepareRenderer(renderer, row, column);
                int modelRow = convertRowIndexToModel(row);
                Object statusValue = getModel().getValueAt(modelRow, 1);
                String status = statusValue == null ? "" : statusValue.toString().toLowerCase();

                if (isRowSelected(row)) {
                    component.setBackground(getSelectionBackground());
                    component.setForeground(getSelectionForeground());
                } else if ("present".equals(status)) {
                    component.setBackground(new Color(220, 245, 220));
                    component.setForeground(Color.BLACK);
                } else if ("absent".equals(status)) {
                    component.setBackground(new Color(255, 225, 225));
                    component.setForeground(Color.BLACK);
                } else if ("late".equals(status)) {
                    component.setBackground(new Color(255, 248, 205));
                    component.setForeground(Color.BLACK);
                } else {
                    component.setBackground(Color.WHITE);
                    component.setForeground(Color.BLACK);
                }

                if (component instanceof JLabel label) {
                    label.setHorizontalAlignment(column == 0 ? SwingConstants.LEFT : SwingConstants.CENTER);
                }

                return component;
            }
        };
        attTable.setDefaultRenderer(Object.class, new DefaultTableCellRenderer());
        attTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        attTable.setFillsViewportHeight(true);

        add(northPanel, BorderLayout.NORTH);
        add(new JScrollPane(attTable), BorderLayout.CENTER);

        btnMark.addActionListener(e -> markAttendance());
        btnLoad.addActionListener(e -> loadAttendance());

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
                        loadAttendance();
                    } else {
                        clearAttendanceView();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            AttendancePanel.this,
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

    private void loadAttendance() {
        Student selectedStudent = (Student) comboStudents.getSelectedItem();
        if (selectedStudent == null) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return;
        }

        int studentId = selectedStudent.getStudentId();
        setLoading(true);

        SwingWorker<AttendanceLoadResult, Void> worker = new SwingWorker<>() {
            @Override
            protected AttendanceLoadResult doInBackground() {
                List<Attendance> attendance = attendanceDAO.getAttendanceByStudent(studentId);
                double percentage = attendanceDAO.getAttendancePercentage(studentId);
                return new AttendanceLoadResult(attendance, percentage);
            }

            @Override
            protected void done() {
                try {
                    AttendanceLoadResult result = get();
                    populateAttendance(result.attendance(), result.percentage());
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            AttendancePanel.this,
                            "Unable to load attendance.",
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

    private void markAttendance() {
        if (comboStudents.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student.");
            return;
        }

        String date = txtDate.getText().trim();
        if (date.isEmpty() || !date.matches("^\\d{4}-\\d{2}-\\d{2}$")) {
            JOptionPane.showMessageDialog(this, "Date must use YYYY-MM-DD format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Student selectedStudent = (Student) comboStudents.getSelectedItem();
        String status = getSelectedStatus();
        setLoading(true);

        SwingWorker<Boolean, Void> worker = new SwingWorker<>() {
            @Override
            protected Boolean doInBackground() {
                return attendanceDAO.markAttendance(selectedStudent.getStudentId(), date, status);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    if (Boolean.TRUE.equals(get())) {
                        JOptionPane.showMessageDialog(AttendancePanel.this, "Attendance marked!");
                        loadAttendance();
                    } else {
                        JOptionPane.showMessageDialog(
                                AttendancePanel.this,
                                "Unable to mark attendance.",
                                "Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    JOptionPane.showMessageDialog(
                            AttendancePanel.this,
                            "Unable to mark attendance.",
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }

    private void populateAttendance(List<Attendance> attendanceList, double percentage) {
        int present = 0;
        int absent = 0;

        tableModel.setRowCount(0);

        for (Attendance attendance : attendanceList) {
            String status = attendance.getStatus();
            if ("present".equalsIgnoreCase(status)) {
                present++;
            } else if ("absent".equalsIgnoreCase(status)) {
                absent++;
            }

            tableModel.addRow(new Object[]{
                    attendance.getDate(),
                    status
            });
        }

        int total = attendanceList.size();
        lblTotal.setText("Total: " + total);
        lblPresent.setText("Present: " + present);
        lblAbsent.setText("Absent: " + absent);
        lblPercentage.setText(String.format("Attendance: %.1f%%", percentage));

        int progressValue = (int) Math.round(percentage);
        pbAttendance.setValue(progressValue);
        pbAttendance.setString(String.format("%.1f%%", percentage));
        updateProgressColor(percentage);
    }

    private void clearAttendanceView() {
        tableModel.setRowCount(0);
        lblTotal.setText("Total: --");
        lblPresent.setText("Present: --");
        lblAbsent.setText("Absent: --");
        lblPercentage.setText("Attendance: --%");
        pbAttendance.setValue(0);
        pbAttendance.setString("--%");
        pbAttendance.setForeground(Color.RED);
    }

    private String getSelectedStatus() {
        if (rbAbsent.isSelected()) {
            return "absent";
        }
        if (rbLate.isSelected()) {
            return "late";
        }
        return "present";
    }

    private void updateProgressColor(double percentage) {
        if (percentage >= 75) {
            pbAttendance.setForeground(new Color(0, 150, 70));
        } else if (percentage >= 50) {
            pbAttendance.setForeground(Color.YELLOW.darker());
        } else {
            pbAttendance.setForeground(Color.RED);
        }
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

    private void setLoading(boolean loading) {
        setCursor(loading ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
        comboStudents.setEnabled(!loading);
        txtDate.setEnabled(!loading);
        rbPresent.setEnabled(!loading);
        rbAbsent.setEnabled(!loading);
        rbLate.setEnabled(!loading);
        btnMark.setEnabled(!loading);
        btnLoad.setEnabled(!loading);
    }

    private record AttendanceLoadResult(List<Attendance> attendance, double percentage) {
    }
}
