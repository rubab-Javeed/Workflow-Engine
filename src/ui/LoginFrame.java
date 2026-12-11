package ui;

import java.awt.*;
import javax.swing.*;
import models.Employee;

public class LoginFrame extends JFrame {
    private final JTextField systemIdField = new JTextField();
    private final JPasswordField tokenField = new JPasswordField();

    public LoginFrame() {
        setTitle("AI-ERP Suite - Secure Access Node");
        setSize(500, 320);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(20, 48, 148));
        header.setPreferredSize(new Dimension(500, 75));
        JLabel title = new JLabel("ENTERPRISE WORKFLOW ENGINE", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        header.add(title, BorderLayout.CENTER);
        add(header, BorderLayout.NORTH);

        JPanel body = new JPanel(null);
        body.setBackground(Color.WHITE);

        JLabel idLabel = new JLabel("System ID:");
        idLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        idLabel.setBounds(55, 35, 130, 30);
        body.add(idLabel);

        systemIdField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        systemIdField.setBounds(235, 32, 200, 36);
        body.add(systemIdField);

        JLabel tokLabel = new JLabel("Security Token:");
        tokLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        tokLabel.setBounds(55, 90, 150, 30);
        body.add(tokLabel);

        tokenField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        tokenField.setBounds(235, 87, 200, 36);
        body.add(tokenField);

        JButton authBtn = new JButton("AUTHENTICATE");
        authBtn.setFont(new Font("SansSerif", Font.BOLD, 13));
        authBtn.setBackground(new Color(16, 163, 108));
        authBtn.setForeground(Color.WHITE);
        authBtn.setFocusPainted(false);
        authBtn.setBounds(235, 142, 200, 42);
        authBtn.addActionListener(e -> handleAuth());
        body.add(authBtn);

        add(body, BorderLayout.CENTER);
    }

    private void handleAuth() {
        String idText = systemIdField.getText().trim();
        String token = new String(tokenField.getPassword());

        if (idText.equalsIgnoreCase("admin") || idText.equalsIgnoreCase("root")) {
            dispose();
            new AdminFrame().setVisible(true);
            return;
        }

        Employee emp = ui.MainAppBridge.authenticate(idText, token);
        if (emp != null) {
            dispose();
            new EmployeeFrame(emp).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid System ID or Security Token.\nTip: Enter 'admin' for Admin Portal, or 'Shaikh' / 'taha' with any token.",
                    "Authentication Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}