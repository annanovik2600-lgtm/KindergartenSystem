package views;

import client.ClientConnection;
import javax.swing.*;
import java.awt.*;

public class TeacherNotificationsPanel extends JPanel {
    private ClientConnection connection;
    private JTextArea notificationsArea;

    public TeacherNotificationsPanel(ClientConnection connection) {
        this.connection = connection;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JLabel titleLabel = new JLabel("Сообщения родителей об отсутствии детей", JLabel.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(titleLabel, BorderLayout.NORTH);

        notificationsArea = new JTextArea();
        notificationsArea.setEditable(false);
        notificationsArea.setBackground(new Color(35, 45, 70));
        notificationsArea.setForeground(Color.WHITE);
        notificationsArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadNotifications());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(new Color(35, 45, 70));
        buttonPanel.add(refreshBtn);

        add(buttonPanel, BorderLayout.SOUTH);
        add(new JScrollPane(notificationsArea), BorderLayout.CENTER);

        loadNotifications();
    }

    private void loadNotifications() {
        try {
            String response = connection.sendCommand("GET_PENDING_NOTIFICATIONS:");
            if (response.startsWith("NOTIFICATIONS:")) {
                String data = response.substring(13);
                if (data.isEmpty()) {
                    notificationsArea.setText("Нет новых сообщений от родителей");
                } else {
                    StringBuilder sb = new StringBuilder();
                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 4) {
                                sb.append("ID: ").append(parts[0]).append("\n");
                                sb.append("Ребёнок: ").append(parts[1]).append("\n");
                                sb.append("Дата: ").append(parts[2]).append("\n");
                                sb.append("Причина: ").append(parts[3]).append("\n");
                                sb.append("\n").append("=".repeat(50)).append("\n\n");
                            }
                        }
                    }
                    notificationsArea.setText(sb.toString());
                }
            } else {
                notificationsArea.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            notificationsArea.setText("Ошибка соединения");
        }
    }
}