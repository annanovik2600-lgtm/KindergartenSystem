package views;

import client.ClientConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ParentRequestsPanel extends JPanel {
    private ClientConnection connection;
    private int childId;
    private JTextArea requestsArea;

    public ParentRequestsPanel(ClientConnection connection, int childId) {
        this.connection = connection;
        this.childId = childId;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JLabel titleLabel = new JLabel("Мои заявки на мероприятия");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(255, 215, 0));
        titleLabel.setBorder(new EmptyBorder(15, 20, 15, 20));
        add(titleLabel, BorderLayout.NORTH);

        requestsArea = new JTextArea();
        requestsArea.setEditable(false);
        requestsArea.setBackground(new Color(45, 55, 80));
        requestsArea.setForeground(Color.WHITE);
        requestsArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        add(new JScrollPane(requestsArea), BorderLayout.CENTER);

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadRequests());

        JPanel bottomPanel = new JPanel();
        bottomPanel.setBackground(new Color(35, 45, 70));
        bottomPanel.add(refreshBtn);
        add(bottomPanel, BorderLayout.SOUTH);

        loadRequests();
    }

    private void loadRequests() {
        try {
            String response = connection.sendCommand("GET_CHILD_REQUESTS:" + childId);
            if (response.startsWith("REQUESTS:")) {
                String data = response.substring(9);
                if (data.isEmpty()) {
                    requestsArea.setText("Вы ещё не подавали заявок");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("МОИ ЗАЯВКИ НА МЕРОПРИЯТИЯ\n");
                    sb.append("=".repeat(95)).append("\n");
                    sb.append(String.format("%-5s %-30s %-25s %-22s %-15s\n",
                            "ID", "Мероприятие", "Дата мероприятия", "Дата заявки", "Статус"));
                    sb.append("-".repeat(125)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 5) {
                                String id = parts[0];
                                String eventName = truncate(parts[1], 28);
                                String eventDate = parts[2];
                                String requestDate = parts[3].length() >= 10 ? parts[3].substring(0, 10) : parts[3];
                                String status = parts[4];

                                String statusText = "";
                                String statusIcon = "";
                                switch (status) {
                                    case "pending": statusText = "На рассмотрении"; statusIcon = ""; break;
                                    case "approved": statusText = "Одобрено"; statusIcon = ""; break;
                                    case "rejected": statusText = "Отклонено"; statusIcon = ""; break;
                                    default: statusText = status; statusIcon = "";
                                }

                                sb.append(String.format("%-5s %-30s %-28s %-19s %-15s\n",
                                        id, eventName, eventDate, requestDate, statusIcon + " " + statusText));
                            }
                        }
                    }
                    sb.append("=".repeat(95));
                    requestsArea.setText(sb.toString());
                }
            } else {
                requestsArea.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            requestsArea.setText("Ошибка соединения: " + ex.getMessage());
        }
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }
}