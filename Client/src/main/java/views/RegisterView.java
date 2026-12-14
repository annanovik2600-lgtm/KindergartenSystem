package views;

import client.ClientConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;

public class RegisterView extends JFrame {
    private JComboBox<String> roleCombo;
    private JTextField loginField, fullNameField, phoneField;
    private JPasswordField passwordField;
    private JTextField childNameField, childBirthField, childGroupField;
    private JTextField groupIdField;
    private JPanel parentPanel, teacherPanel;
    private ClientConnection connection;

    public RegisterView() {
        setTitle("Регистрация в системе ДОУ");
        setSize(800, 780);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        try {
            connection = new ClientConnection();
            connection.connect("localhost", 8080);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Сервер недоступен. Попробуйте позже.");
        }

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 35, 60));
        mainPanel.setBorder(new EmptyBorder(40, 60, 40, 60));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(25, 35, 60));
        topPanel.setBorder(new EmptyBorder(0, 0, 40, 0));

        JLabel titleLabel = new JLabel("Регистрация в системе", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 32));
        titleLabel.setForeground(new Color(255, 215, 0));

        JLabel subtitleLabel = new JLabel("Заполните форму для отправки заявки администратору", JLabel.CENTER);
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitleLabel.setForeground(new Color(200, 200, 210));

        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(subtitleLabel, BorderLayout.SOUTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(25, 35, 60));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 15, 10, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        roleCombo = new JComboBox<>(new String[]{"Родитель", "Воспитатель"});
        roleCombo.setBackground(new Color(50, 60, 85));
        roleCombo.setForeground(Color.WHITE);
        addField(formPanel, "Роль:", roleCombo, gbc, row++);

        loginField = new JTextField(20);
        styleTextField(loginField);
        addField(formPanel, "Логин:", loginField, gbc, row++);

        passwordField = new JPasswordField(20);
        styleTextField(passwordField);
        addField(formPanel, "Пароль:", passwordField, gbc, row++);

        fullNameField = new JTextField(20);
        styleTextField(fullNameField);
        addField(formPanel, "ФИО:", fullNameField, gbc, row++);

        phoneField = new JTextField(20);
        styleTextField(phoneField);
        addField(formPanel, "Телефон:", phoneField, gbc, row++);

        parentPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        parentPanel.setBackground(new Color(25, 35, 60));
        parentPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200)),
                "Данные ребёнка",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(255, 215, 0)
        ));

        JLabel childNameLabel = new JLabel("ФИО ребёнка:");
        childNameLabel.setForeground(new Color(255, 230, 150));
        childNameField = new JTextField(20);
        styleTextField(childNameField);

        JLabel childBirthLabel = new JLabel("Дата рождения (ГГГГ-ММ-ДД):");
        childBirthLabel.setForeground(new Color(255, 230, 150));
        childBirthField = new JTextField(20);
        styleTextField(childBirthField);

        JLabel childGroupLabel = new JLabel("ID группы ребёнка:");
        childGroupLabel.setForeground(new Color(255, 230, 150));
        childGroupField = new JTextField(20);
        styleTextField(childGroupField);

        parentPanel.add(childNameLabel);
        parentPanel.add(childNameField);
        parentPanel.add(childBirthLabel);
        parentPanel.add(childBirthField);
        parentPanel.add(childGroupLabel);
        parentPanel.add(childGroupField);

        teacherPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        teacherPanel.setBackground(new Color(25, 35, 60));
        teacherPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200)),
                "Данные воспитателя",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(255, 215, 0)
        ));

        JLabel groupIdLabel = new JLabel("ID группы:");
        groupIdLabel.setForeground(new Color(255, 230, 150));
        groupIdField = new JTextField(20);
        styleTextField(groupIdField);

        teacherPanel.setVisible(false);
        parentPanel.setVisible(true);

        gbc.gridwidth = 2;
        gbc.gridy = row++;
        formPanel.add(parentPanel, gbc);
        formPanel.add(teacherPanel, gbc);

        roleCombo.addActionListener(e -> {
            boolean isParent = roleCombo.getSelectedItem().equals("Родитель");
            parentPanel.setVisible(isParent);
            teacherPanel.setVisible(!isParent);
            formPanel.revalidate();
            formPanel.repaint();
        });

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(25, 35, 60));

        JButton submitButton = new JButton("Отправить заявку");
        submitButton.setFont(new Font("Segoe UI", Font.BOLD, 16));
        submitButton.setBackground(new Color(255, 160, 50));
        submitButton.setForeground(Color.WHITE);
        submitButton.setFocusPainted(false);
        submitButton.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        submitButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        submitButton.addActionListener(e -> sendRequest());

        buttonPanel.add(submitButton);
        gbc.gridy = row++;
        formPanel.add(buttonPanel, gbc);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);
        add(mainPanel);
    }

    private void addField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(255, 230, 150));
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void styleTextField(JTextField field) {
        field.setBackground(new Color(50, 60, 85));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
    }

    private void styleTextField(JPasswordField field) {
        field.setBackground(new Color(50, 60, 85));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
    }

    private void sendRequest() {
        String role = roleCombo.getSelectedItem().equals("Родитель") ? "PARENT" : "TEACHER";
        String login = loginField.getText().trim();
        String password = new String(passwordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String phone = phoneField.getText().trim();

        if (login.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все обязательные поля (логин, пароль, ФИО)", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            String command = "REGISTER_REQUEST:" + role + ":" + login + ":" + password + ":" + fullName + ":" + "noemail@temp.com" + ":" + phone;

            if (role.equals("PARENT")) {
                String childName = childNameField.getText().trim();
                String childBirth = childBirthField.getText().trim();
                String childGroup = childGroupField.getText().trim();
                if (childName.isEmpty() || childBirth.isEmpty() || childGroup.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Заполните все данные ребёнка", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                command += ":" + childName + ":" + childBirth + ":" + childGroup;
            } else {
                String groupId = groupIdField.getText().trim();
                if (groupId.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Укажите ID группы", "Ошибка", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                command += ":" + groupId;
            }

            String response = connection.sendCommand(command);
            JOptionPane.showMessageDialog(this, response);

            if (response.startsWith("OK")) {
                dispose();
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }
}