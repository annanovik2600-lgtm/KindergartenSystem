package views;

import client.ClientConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import models.Admin;

public class LoginView extends JFrame {
    private JTextField loginField;
    private JPasswordField passwordField;
    private JButton loginButton;

    public LoginView() {
        setTitle("Система управления услугами ДОУ");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 35, 60));
        mainPanel.setBorder(new EmptyBorder(40, 60, 40, 60));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(25, 35, 60));
        topPanel.setBorder(new EmptyBorder(0, 0, 40, 0));

        JLabel titleLabel = new JLabel("Добро пожаловать!", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
        titleLabel.setForeground(new Color(255, 215, 0));

        JLabel subtitleLabel = new JLabel("Войдите в систему", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        subtitleLabel.setForeground(new Color(200, 200, 210));

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(subtitleLabel, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(25, 35, 60));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(12, 15, 12, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel loginLabel = new JLabel("Логин");
        loginLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        loginLabel.setForeground(new Color(255, 230, 150));
        gbc.gridx = 0;
        gbc.gridy = 0;
        formPanel.add(loginLabel, gbc);

        loginField = new JTextField(20);
        loginField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        loginField.setBackground(new Color(50, 60, 85));
        loginField.setForeground(Color.WHITE);
        loginField.setCaretColor(Color.WHITE);
        loginField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        gbc.gridx = 1;
        gbc.gridy = 0;
        formPanel.add(loginField, gbc);

        JLabel passwordLabel = new JLabel("Пароль");
        passwordLabel.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordLabel.setForeground(new Color(255, 230, 150));
        gbc.gridx = 0;
        gbc.gridy = 1;
        formPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        passwordField.setBackground(new Color(50, 60, 85));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(12, 15, 12, 15)
        ));
        gbc.gridx = 1;
        gbc.gridy = 1;
        formPanel.add(passwordField, gbc);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(25, 35, 60));

        loginButton = new JButton("Войти");
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        loginButton.setBackground(new Color(255, 160, 50));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);
        loginButton.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        loginButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        loginButton.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(255, 120, 20));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                loginButton.setBackground(new Color(255, 160, 50));
            }
        });

        JButton registerBtn = new JButton("Регистрация");
        registerBtn.setFont(new Font("Segoe UI", Font.BOLD, 16));
        registerBtn.setBackground(new Color(60, 80, 100));
        registerBtn.setForeground(Color.WHITE);
        registerBtn.setFocusPainted(false);
        registerBtn.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        registerBtn.setCursor(new Cursor(Cursor.HAND_CURSOR));

        registerBtn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                registerBtn.setBackground(new Color(80, 100, 120));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                registerBtn.setBackground(new Color(60, 80, 100));
            }
        });

        buttonPanel.add(loginButton);
        buttonPanel.add(registerBtn);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(30, 15, 15, 15);
        formPanel.add(buttonPanel, gbc);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        loginButton.addActionListener(e -> doLogin());

        registerBtn.addActionListener(e -> {
            try {
                new RegisterView().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка открытия окна регистрации: " + ex.getMessage());
            }
        });
    }

    private void doLogin() {
        String login = loginField.getText();
        String password = new String(passwordField.getPassword());

        if (login.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все поля", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            ClientConnection connection = new ClientConnection();
            connection.connect("localhost", 8080);
            String response = connection.sendCommand("LOGIN:" + login + ":" + password);

            if (response.startsWith("OK")) {
                String[] parts = response.split(":");
                String role = parts[1];
                int userId = Integer.parseInt(parts[2]);

                JOptionPane.showMessageDialog(this, "Добро пожаловать, " + login + "!");

                if (role.equals("TEACHER")) {
                    String groupResp = connection.sendCommand("GET_TEACHER_GROUP:" + userId);
                    if (groupResp.startsWith("GROUP:")) {
                        int groupId = Integer.parseInt(groupResp.split(":")[1]);
                        new DashboardView(connection, role, userId, groupId, -1).setVisible(true);
                        dispose();
                    }
                } else if (role.equals("PARENT")) {
                    String childResp = connection.sendCommand("GET_PARENT_CHILD:" + userId);
                    if (childResp.startsWith("CHILD:")) {
                        int childId = Integer.parseInt(childResp.split(":")[1]);
                        new DashboardView(connection, role, userId, -1, childId).setVisible(true);
                        dispose();
                    }
                } else if (role.equals("ADMIN")) {
                    Admin admin = new Admin("Администратор", "", "", login, "", "ADMIN", "Директор", 50000, "полный");
                    System.out.println("Создан объект: " + admin.getInfo());
                    new AdminView(connection).setVisible(true);
                    dispose();
                }
            } else {
                connection.close();
                JOptionPane.showMessageDialog(this, response.replace("ERROR:", ""), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Ошибка подключения к серверу");
        }
    }

}