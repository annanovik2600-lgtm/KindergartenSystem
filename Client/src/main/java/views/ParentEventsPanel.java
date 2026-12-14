package views;

import client.ClientConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class ParentEventsPanel extends JPanel {
    private ClientConnection connection;
    private int childId;
    private JTextArea eventsArea;

    public ParentEventsPanel(ClientConnection connection, int childId) {
        this.connection = connection;
        this.childId = childId;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(35, 45, 70));
        topPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("Доступные мероприятия (экскурсии и кружки)");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        titleLabel.setForeground(new Color(255, 215, 0));
        topPanel.add(titleLabel, BorderLayout.WEST);

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadEvents());
        topPanel.add(refreshBtn, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        eventsArea = new JTextArea();
        eventsArea.setEditable(false);
        eventsArea.setBackground(new Color(45, 55, 80));
        eventsArea.setForeground(Color.WHITE);
        eventsArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        add(new JScrollPane(eventsArea), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new FlowLayout());
        bottomPanel.setBackground(new Color(35, 45, 70));

        JTextField eventIdField = new JTextField(5);
        eventIdField.setBackground(new Color(50, 60, 85));
        eventIdField.setForeground(Color.WHITE);

        JButton requestBtn = new JButton("Подать заявку");
        requestBtn.setBackground(new Color(255, 160, 50));
        requestBtn.setForeground(Color.WHITE);
        requestBtn.addActionListener(e -> {
            String idStr = eventIdField.getText();
            if (idStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Введите ID мероприятия");
                return;
            }
            try {
                int eventId = Integer.parseInt(idStr);
                String response = connection.sendCommand("REQUEST_EVENT:" + eventId + ":" + childId);
                JOptionPane.showMessageDialog(this, response);
                if (response.startsWith("OK")) {
                    eventIdField.setText("");
                    loadEvents();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
            }
        });

        bottomPanel.add(new JLabel("ID мероприятия:"));
        bottomPanel.add(eventIdField);
        bottomPanel.add(requestBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        loadEvents();
    }

    private void loadEvents() {
        try {
            String response = connection.sendCommand("GET_ACTIVE_EVENTS:");
            if (response.startsWith("EVENTS:")) {
                String data = response.substring(7);
                if (data.isEmpty()) {
                    eventsArea.setText("Нет доступных мероприятий");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("ДОСТУПНЫЕ МЕРОПРИЯТИЯ\n");
                    sb.append("=".repeat(115)).append("\n");
                    sb.append(String.format("%-5s %-42s %-25s %-35s %-38s %-45s %-8s\n",
                            "ID", "Название", "Тип", "Дата", "Время", "Место", "Свободно"));
                    sb.append("-".repeat(155)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length >= 9) {
                                String id = parts[0];
                                String name = parts[1].length() > 33 ? parts[1].substring(0, 30) + "..." : parts[1];
                                String type = parts[2].equals("excursion") ? "Экскурсия" : "Кружок";
                                String date = parts[5];
                                String startTime = parts[6];
                                String endTime = parts[7];
                                String location = parts[4].length() > 23 ? parts[4].substring(0, 20) + "..." : parts[4];
                                String max = parts[8];

                                sb.append(String.format("%-5s %-35s %-22s %-22s %-28s %-35s %-8s\n",
                                        id, name, type, date, startTime + "-" + endTime, location, max));
                            }
                        }
                    }
                    sb.append("=".repeat(115));
                    eventsArea.setText(sb.toString());
                }
            } else {
                eventsArea.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            eventsArea.setText("Ошибка соединения: " + ex.getMessage());
        }
    }
}