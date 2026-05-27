package com.sms;

import com.formdev.flatlaf.FlatLightLaf;
import com.sms.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UnsupportedLookAndFeelException;

public class Main {
    public static void main(String[] args) {
        try {
            if (!FlatLightLaf.setup()) {
                throw new UnsupportedLookAndFeelException("Unable to initialize FlatLightLaf");
            }
        } catch (UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
