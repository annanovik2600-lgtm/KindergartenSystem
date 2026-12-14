package views;

import client.ClientConnection;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.border.TitledBorder;

public class ParentAbsencePanel extends JPanel {
    private ClientConnection connection;
    private int childId;
    private JTextArea historyArea;

    public ParentAbsencePanel(ClientConnection connection, int childId) {
        this.connection = connection;
        this.childId = childId;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JPanel topPanel = createFormPanel();
        add(topPanel, BorderLayout.NORTH);

        JPanel bottomPanel = createHistoryPanel();
        add(bottomPanel, BorderLayout.CENTER);

        loadHistory();
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(35, 45, 70));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel dateLabel = new JLabel("Дата отсутствия:");
        dateLabel.setForeground(new Color(255, 230, 150));
        panel.add(dateLabel, gbc);

        JTextField dateField = new JTextField(10);
        dateField.setText(LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")));
        styleTextField(dateField);
        gbc.gridx = 1;
        panel.add(dateField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        JLabel reasonLabel = new JLabel("Причина:");
        reasonLabel.setForeground(new Color(255, 230, 150));
        panel.add(reasonLabel, gbc);

        JComboBox<String> reasonCombo = new JComboBox<>(new String[]{
                "Болезнь", "Семейные обстоятельства", "Поездка", "Другое"
        });
        reasonCombo.setBackground(new Color(50, 60, 85));
        reasonCombo.setForeground(Color.WHITE);
        gbc.gridx = 1;
        panel.add(reasonCombo, gbc);

        JButton sendBtn = new JButton("Сообщить об отсутствии");
        sendBtn.setBackground(new Color(255, 160, 50));
        sendBtn.setForeground(Color.WHITE);
        sendBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sendBtn.addActionListener(e -> {
            String date = dateField.getText();
            String reason = (String) reasonCombo.getSelectedItem();

            try {
                String response = connection.sendCommand("ADD_ABSENCE_NOTIFICATION:" + childId + ":" + date + ":" + reason);
                JOptionPane.showMessageDialog(this, response);
                if (response.startsWith("OK")) {
                    loadHistory();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
            }
        });

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        panel.add(sendBtn, gbc);

        return panel;
    }

    private JPanel createHistoryPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 45, 70));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200)),
                "История сообщений",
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

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadHistory());

        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(historyArea), BorderLayout.CENTER);

        return panel;
    }

    private void loadHistory() {
        try {
            String response = connection.sendCommand("GET_CHILD_NOTIFICATIONS:" + childId);
            if (response.startsWith("NOTIFICATIONS:")) {
                String data = response.substring(13);
                if (data.isEmpty()) {
                    historyArea.setText("Нет отправленных сообщений");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("ИСТОРИЯ СООБЩЕНИЙ ОБ ОТСУТСТВИИ\n");
                    sb.append("=".repeat(70)).append("\n");
                    sb.append(String.format("%-22s %-40s %-25s\n", "Дата", "Причина", "Статус"));
                    sb.append("-".repeat(120)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 3) {
                                String date = parts[0];
                                String reason = truncate(parts[1], 23);
                                String statusText = "";
                                switch (parts[2]) {
                                    case "pending": statusText = "На рассмотрении"; break;
                                    case "approved": statusText = "Подтверждено"; break;
                                    case "rejected": statusText = "Отклонено"; break;
                                    default: statusText = parts[2];
                                }
                                sb.append(String.format("%-22s %-35s %-15s\n", date, reason, statusText));
                            }
                        }
                    }
                    sb.append("=".repeat(70));
                    historyArea.setText(sb.toString());
                }
            } else {
                historyArea.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            historyArea.setText("Ошибка соединения");
        }
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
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
}