package views;

import client.ClientConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

public class AttendanceView extends JPanel {
    private ClientConnection connection;
    private int groupId;
    private JPanel childrenPanel;
    private Map<Integer, JComboBox<String>> statusMap;
    private JLabel dateLabel;
    private LocalDate selectedDate;

    public AttendanceView(ClientConnection connection, int groupId) {
        this.connection = connection;
        this.groupId = groupId;
        this.statusMap = new HashMap<>();
        this.selectedDate = LocalDate.now();

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JPanel topPanel = createTopPanel();
        add(topPanel, BorderLayout.NORTH);

        childrenPanel = new JPanel();
        childrenPanel.setLayout(new BoxLayout(childrenPanel, BoxLayout.Y_AXIS));
        childrenPanel.setBackground(new Color(45, 55, 80));

        JScrollPane scrollPane = new JScrollPane(childrenPanel);
        scrollPane.getViewport().setBackground(new Color(45, 55, 80));
        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();
        add(bottomPanel, BorderLayout.SOUTH);

        loadChildren();
    }

    private JPanel createTopPanel() {
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(new Color(35, 45, 70));
        topPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        JLabel instructionLabel = new JLabel("Отметьте отсутствующих детей:");
        instructionLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        instructionLabel.setForeground(new Color(255, 230, 150));
        topPanel.add(instructionLabel);

        dateLabel = new JLabel("Дата: " + selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
        dateLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        dateLabel.setForeground(Color.WHITE);
        topPanel.add(dateLabel);

        JButton changeDateBtn = new JButton("Изменить дату");
        changeDateBtn.setBackground(new Color(60, 80, 100));
        changeDateBtn.setForeground(Color.WHITE);
        changeDateBtn.setFocusPainted(false);
        changeDateBtn.addActionListener(e -> changeDate());
        topPanel.add(changeDateBtn);

        return topPanel;
    }

    private void changeDate() {
        String dateStr = JOptionPane.showInputDialog(this,
                "Введите дату (ГГГГ-ММ-ДД):",
                selectedDate.toString());
        if (dateStr != null && !dateStr.isEmpty()) {
            try {
                selectedDate = LocalDate.parse(dateStr);
                dateLabel.setText("Дата: " + selectedDate.format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
                loadChildren();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Неверный формат даты");
            }
        }
    }

    private void loadChildren() {
        childrenPanel.removeAll();
        statusMap.clear();

        try {
            String response = connection.sendCommand("GET_GROUP_CHILDREN:" + groupId);
            if (response.startsWith("CHILDREN:")) {
                String data = response.substring(9);
                String[] children = data.split("\\|");

                for (String child : children) {
                    if (child.isEmpty()) continue;
                    String[] parts = child.split(";");
                    int childId = Integer.parseInt(parts[0]);
                    String childName = parts[1];

                    JPanel childRow = new JPanel(new BorderLayout());
                    childRow.setBackground(new Color(50, 60, 85));
                    childRow.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createLineBorder(new Color(70, 80, 105), 1),
                            BorderFactory.createEmptyBorder(8, 15, 8, 15)
                    ));
                    childRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

                    JLabel nameLabel = new JLabel(childName);
                    nameLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
                    nameLabel.setForeground(Color.WHITE);
                    childRow.add(nameLabel, BorderLayout.WEST);

                    JComboBox<String> statusCombo = new JComboBox<>(new String[]{"Присутствует", "Отсутствует", "Болеет", "Заявление от родителей"});
                    statusCombo.setBackground(new Color(35, 45, 70));
                    statusCombo.setForeground(Color.WHITE);
                    statusCombo.setSelectedIndex(0);
                    childRow.add(statusCombo, BorderLayout.EAST);

                    childrenPanel.add(childRow);
                    statusMap.put(childId, statusCombo);
                }
            } else {
                JLabel errorLabel = new JLabel("Нет детей в группе");
                errorLabel.setForeground(Color.RED);
                childrenPanel.add(errorLabel);
            }
        } catch (Exception ex) {
            JLabel errorLabel = new JLabel("Ошибка загрузки: " + ex.getMessage());
            errorLabel.setForeground(Color.RED);
            childrenPanel.add(errorLabel);
        }

        childrenPanel.revalidate();
        childrenPanel.repaint();
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        bottomPanel.setBackground(new Color(35, 45, 70));

        JButton saveButton = new JButton("Сохранить посещаемость");
        saveButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        saveButton.setBackground(new Color(255, 160, 50));
        saveButton.setForeground(Color.WHITE);
        saveButton.setFocusPainted(false);
        saveButton.setBorder(BorderFactory.createEmptyBorder(10, 25, 10, 25));
        saveButton.setCursor(new Cursor(Cursor.HAND_CURSOR));
        saveButton.addActionListener(e -> saveAttendance());

        bottomPanel.add(saveButton);
        return bottomPanel;
    }

    private void saveAttendance() {
        StringBuilder command = new StringBuilder("SAVE_ATTENDANCE:" + selectedDate.toString());

        for (Map.Entry<Integer, JComboBox<String>> entry : statusMap.entrySet()) {
            int childId = entry.getKey();
            String statusText = (String) entry.getValue().getSelectedItem();
            String statusCode;
            switch (statusText) {
                case "Присутствует": statusCode = "present"; break;
                case "Отсутствует": statusCode = "absent"; break;
                case "Болеет": statusCode = "sick"; break;
                case "Заявление от родителей": statusCode = "parent_request"; break;
                default: statusCode = "present";
            }
            command.append(":").append(childId).append(":").append(statusCode);
        }

        try {
            String response = connection.sendCommand(command.toString());
            JOptionPane.showMessageDialog(this, response);
            if (response.startsWith("OK")) {
                loadChildren(); // обновляем список
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }
}