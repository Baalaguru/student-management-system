package com.sms.ui;

import com.sms.dao.AdminDAO;
import com.sms.model.Admin;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.Arrays;

public class LoginFrame extends JFrame {
    private final JTextField txtUsername;
    private final JPasswordField txtPassword;
    private final JButton btnLogin;
    private final JLabel lblError;
    private final AdminDAO adminDAO;

    public LoginFrame() {
        adminDAO = new AdminDAO();

        setTitle("SMS - Login");
        setSize(400, 300);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 35, 25, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Student Management System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(lblTitle, gbc);

        JLabel lblSubtitle = new JLabel("Admin Login", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblSubtitle.setForeground(Color.GRAY);
        gbc.gridy = 1;
        mainPanel.add(lblSubtitle, gbc);

        JLabel lblUsername = new JLabel("Username");
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0;
        mainPanel.add(lblUsername, gbc);

        txtUsername = new JTextField(18);
        gbc.gridx = 1;
        gbc.weightx = 1;
        mainPanel.add(txtUsername, gbc);

        JLabel lblPassword = new JLabel("Password");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0;
        mainPanel.add(lblPassword, gbc);

        txtPassword = new JPasswordField(18);
        gbc.gridx = 1;
        gbc.weightx = 1;
        mainPanel.add(txtPassword, gbc);

        lblError = new JLabel(" ");
        lblError.setForeground(Color.RED);
        lblError.setVisible(false);
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(lblError, gbc);

        btnLogin = new JButton("Login");
        btnLogin.setBackground(new Color(0, 102, 204));
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setFocusPainted(false);
        gbc.gridy = 5;
        mainPanel.add(btnLogin, gbc);

        add(mainPanel);
        getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    performLogin();
                }
            }
        });
    }

    private void performLogin() {
        String username = txtUsername.getText().trim();
        char[] passwordChars = txtPassword.getPassword();
        String password = new String(passwordChars);
        Arrays.fill(passwordChars, '\0');

        if (username.isEmpty() || password.isEmpty()) {
            showError("Please fill all fields.");
            return;
        }

        setLoading(true);
        lblError.setVisible(false);

        SwingWorker<Admin, Void> worker = new SwingWorker<>() {
            @Override
            protected Admin doInBackground() {
                return adminDAO.login(username, password);
            }

            @Override
            protected void done() {
                setLoading(false);

                try {
                    Admin admin = get();
                    if (admin != null) {
                        dispose();
                        new MainDashboard(admin.getUsername()).setVisible(true);
                    } else {
                        showError("Invalid username or password.");
                        txtPassword.setText("");
                        txtPassword.requestFocusInWindow();
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                    showError("Unable to login. Please try again.");
                    txtPassword.setText("");
                    txtPassword.requestFocusInWindow();
                }
            }
        };

        worker.execute();
    }

    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
    }

    private void setLoading(boolean loading) {
        btnLogin.setEnabled(!loading);
        txtUsername.setEnabled(!loading);
        txtPassword.setEnabled(!loading);
        setCursor(loading ? Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR) : Cursor.getDefaultCursor());
    }
}
