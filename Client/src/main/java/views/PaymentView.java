package views;

import client.ClientConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class PaymentView extends JPanel {
    private ClientConnection connection;
    private int childId;
    private JTextArea historyArea;
    private JTextField periodField, amountField;
    private JPasswordField cardField, passwordField;

    public PaymentView(ClientConnection connection, int childId) {
        this.connection = connection;
        this.childId = childId;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        JPanel centerPanel = createPaymentForm();
        JScrollPane scrollPane = new JScrollPane(centerPanel);
        scrollPane.getViewport().setBackground(new Color(45, 55, 80));
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = createHistoryPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        loadPaymentHistory();
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(35, 45, 70));
        topPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Оплата услуг детского сада");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        titleLabel.setForeground(new Color(255, 215, 0));
        topPanel.add(titleLabel, BorderLayout.WEST);

        return topPanel;
    }

    private JPanel createPaymentForm() {
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(45, 55, 80));
        formPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridwidth = 1;
        gbc.gridy = 0;
        gbc.gridx = 0;
        JLabel periodLabel = new JLabel("Период оплаты (месяц и год):");
        periodLabel.setForeground(Color.WHITE);
        formPanel.add(periodLabel, gbc);

        periodField = new JTextField(15);
        periodField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
        styleTextField(periodField);
        gbc.gridx = 1;
        formPanel.add(periodField, gbc);

        gbc.gridy = 1;
        gbc.gridx = 0;
        JLabel amountLabel = new JLabel("Сумма к оплате (BYN):");
        amountLabel.setForeground(Color.WHITE);
        formPanel.add(amountLabel, gbc);

        amountField = new JTextField(15);
        amountField.setText("350.00");
        styleTextField(amountField);
        gbc.gridx = 1;
        formPanel.add(amountField, gbc);

        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(100, 150, 200));
        formPanel.add(separator, gbc);

        JLabel secureLabel = new JLabel("Введите данные для оплаты");
        secureLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        secureLabel.setForeground(new Color(255, 230, 150));
        gbc.gridy = 3;
        formPanel.add(secureLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 4;
        gbc.gridx = 0;
        JLabel cardLabel = new JLabel("Номер карты:");
        cardLabel.setForeground(Color.WHITE);
        formPanel.add(cardLabel, gbc);

        cardField = new JPasswordField(15);
        stylePasswordField(cardField);
        gbc.gridx = 1;
        formPanel.add(cardField, gbc);

        gbc.gridy = 5;
        gbc.gridx = 0;
        JLabel passwordLabel = new JLabel("Пароль аккаунта (подтверждение):");
        passwordLabel.setForeground(Color.WHITE);
        formPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(15);
        stylePasswordField(passwordField);
        gbc.gridx = 1;
        formPanel.add(passwordField, gbc);

        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        JButton payButton = new JButton("Оплатить");
        payButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        payButton.setBackground(new Color(255, 160, 50));
        payButton.setForeground(Color.WHITE);
        payButton.setFocusPainted(false);
        payButton.setBorder(BorderFactory.createEmptyBorder(12, 30, 12, 30));
        payButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        payButton.addActionListener(e -> processPayment());
        formPanel.add(payButton, gbc);

        return formPanel;
    }

    private JPanel createHistoryPanel() {
        JPanel historyPanel = new JPanel(new BorderLayout());
        historyPanel.setBackground(new Color(35, 45, 70));
        historyPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200)),
                "История платежей",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(255, 215, 0)
        ));

        historyArea = new JTextArea();
        historyArea.setEditable(false);
        historyArea.setBackground(new Color(45, 55, 80));
        historyArea.setForeground(Color.WHITE);
        historyArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JScrollPane scrollPane = new JScrollPane(historyArea);
        scrollPane.setPreferredSize(new Dimension(0, 150));
        historyPanel.add(scrollPane, BorderLayout.CENTER);

        return historyPanel;
    }

    private void loadPaymentHistory() {
        try {
            String response = connection.sendCommand("GET_CHILD_PAYMENTS:" + childId);
            if (response.startsWith("PAYMENTS:")) {
                String data = response.substring(9);
                if (data.isEmpty()) {
                    historyArea.setText("История платежей пуста");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("ИСТОРИЯ ПЛАТЕЖЕЙ\n");
                    sb.append("=".repeat(85)).append("\n");
                    sb.append(String.format("%-30s %-25s %-20s %-15s\n", "Дата", "Период", "Сумма", "Статус"));
                    sb.append("-".repeat(85)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 4) {
                                String amount = parts[0];
                                String period = parts[1];
                                String date = parts[2].length() >= 10 ? parts[2].substring(0, 10) : parts[2];
                                String status = parts[3];

                                String statusText = status.equals("completed") ? "Оплачен" : status;

                                sb.append(String.format("%-25s %-20s %-15s %-10s\n",
                                        date, period, amount + " BYN", statusText));
                            }
                        }
                    }
                    sb.append("=".repeat(85));
                    historyArea.setText(sb.toString());
                }
            } else {
                historyArea.setText("Ошибка загрузки истории");
            }
        } catch (Exception ex) {
            historyArea.setText("Ошибка соединения");
        }
    }

    private void processPayment() {
        String period = periodField.getText().trim();
        String amountStr = amountField.getText().trim();
        String cardNumber = new String(cardField.getPassword()).trim();
        String password = new String(passwordField.getPassword());

        if (period.isEmpty() || amountStr.isEmpty() || cardNumber.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Заполните все поля", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Неверная сумма", "Ошибка", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Подтвердите оплату:\n" +
                        "Период: " + period + "\n" +
                        "Сумма: " + amount + " BYN\n" +
                        "Карта: ****" + (cardNumber.length() >= 4 ? cardNumber.substring(cardNumber.length() - 4) : "****") + "\n\n" +
                        "Оплатить?",
                "Подтверждение оплаты",
                JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            String command = "MAKE_PAYMENT:" + childId + ":" + period + ":" + amount + ":" + cardNumber + ":" + password;
            String response = connection.sendCommand(command);

            if (response.startsWith("OK")) {
                JOptionPane.showMessageDialog(this, "Оплата успешно произведена!\nСпасибо за своевременную оплату.", "Успех", JOptionPane.INFORMATION_MESSAGE);
                periodField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("MMMM yyyy")));
                amountField.setText("350.00");
                cardField.setText("");
                passwordField.setText("");
                loadPaymentHistory();
            } else {
                JOptionPane.showMessageDialog(this, response.replace("ERROR:", ""), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка соединения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void styleTextField(JTextField field) {
        field.setBackground(new Color(50, 60, 85));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }

    private void stylePasswordField(JPasswordField field) {
        field.setBackground(new Color(50, 60, 85));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
    }
}