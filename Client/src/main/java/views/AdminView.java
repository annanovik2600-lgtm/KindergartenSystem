package views;

import client.ClientConnection;
import javax.swing.*;
import java.awt.*;
import javax.swing.border.TitledBorder;
import java.io.IOException;

public class AdminView extends JFrame {
    private ClientConnection connection;
    private JTabbedPane tabbedPane;
    private JTextArea eventsArea;
    public AdminView(ClientConnection connection) {
        this.connection = connection;
        setTitle("Панель администратора ДОУ");
        setSize(800, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Пользователи", createUsersPanel());
        tabbedPane.addTab("Заявки", createRequestsPanel());
        tabbedPane.addTab("Платежи", createPaymentsPanel());
        tabbedPane.addTab("Мероприятия", createEventsPanel());
        tabbedPane.addTab("Заявки на мероприятия", createEventRequestsPanel());
        tabbedPane.addTab("Создание расписания", createSchedulePanel());
        tabbedPane.addTab("Отчёты", createReportPanel());
        add(tabbedPane);
    }

    private JPanel createUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 45, 70));

        JTextArea usersArea = new JTextArea();
        usersArea.setEditable(false);
        usersArea.setBackground(new Color(45, 55, 80));
        usersArea.setForeground(Color.WHITE);  // ← УСТАНОВИТЬ БЕЛЫЙ ТЕКСТ
        usersArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadUsers(usersArea));

        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(usersArea), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createAddEventPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(35, 45, 70));
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200)),
                "Добавить мероприятие",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(255, 215, 0)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField nameField = new JTextField(15);
        JComboBox<String> typeCombo = new JComboBox<>(new String[]{"excursion", "club"});
        JTextField descField = new JTextField(20);
        JTextField locationField = new JTextField(15);
        JTextField dateField = new JTextField(10);
        JTextField startTimeField = new JTextField(5);
        JTextField endTimeField = new JTextField(5);
        JTextField maxField = new JTextField(5);

        int row = 0;
        addField(panel, "Название:", nameField, gbc, row++);
        addField(panel, "Тип:", typeCombo, gbc, row++);
        addField(panel, "Описание:", descField, gbc, row++);
        addField(panel, "Место:", locationField, gbc, row++);
        addField(panel, "Дата (ГГГГ-ММ-ДД):", dateField, gbc, row++);
        addField(panel, "Время начала (ЧЧ:ММ):", startTimeField, gbc, row++);
        addField(panel, "Время окончания (ЧЧ:ММ):", endTimeField, gbc, row++);
        addField(panel, "Макс. участников:", maxField, gbc, row++);

        JButton addBtn = new JButton("Добавить мероприятие");
        addBtn.setBackground(new Color(255, 160, 50));
        addBtn.setForeground(Color.WHITE);
        addBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();
            String description = descField.getText().trim();
            String location = locationField.getText().trim();
            String date = dateField.getText().trim();
            String startTime = startTimeField.getText().trim();
            String endTime = endTimeField.getText().trim();
            String max = maxField.getText().trim();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите название мероприятия", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (description.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите описание мероприятия", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (location.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите место проведения", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (date.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите дату (ГГГГ-ММ-ДД)", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (startTime.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите время начала (ЧЧ:ММ)", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (endTime.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите время окончания (ЧЧ:ММ)", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (max.isEmpty()) {
                JOptionPane.showMessageDialog(panel, "Введите максимальное количество участников", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!date.matches("\\d{4}-\\d{2}-\\d{2}")) {
                JOptionPane.showMessageDialog(panel, "Неверный формат даты. Используйте ГГГГ-ММ-ДД (например, 2025-05-20)", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (!startTime.matches("\\d{2}:\\d{2}")) {
                JOptionPane.showMessageDialog(panel, "Неверный формат времени начала. Используйте ЧЧ:ММ (например, 10:00)", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!endTime.matches("\\d{2}:\\d{2}")) {
                JOptionPane.showMessageDialog(panel, "Неверный формат времени окончания. Используйте ЧЧ:ММ (например, 12:00)", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (startTime.compareTo(endTime) >= 0) {
                JOptionPane.showMessageDialog(panel, "Время начала должно быть меньше времени окончания", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int maxParticipants;
            try {
                maxParticipants = Integer.parseInt(max);
                if (maxParticipants <= 0) {
                    JOptionPane.showMessageDialog(panel, "Максимальное количество участников должно быть больше 0", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(panel, "Введите корректное число для максимального количества участников", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
                return;
            }

            String command = "ADD_EVENT:" + name + ":" + type + ":" + description + ":" + location + ":" + date + ":" + startTime + ":" + endTime + ":" + maxParticipants;
            try {
                String response = connection.sendCommand(command);
                if (response.startsWith("OK")) {
                    JOptionPane.showMessageDialog(panel, response, "Успех", JOptionPane.INFORMATION_MESSAGE);
                    nameField.setText("");
                    descField.setText("");
                    locationField.setText("");
                    dateField.setText("");
                    startTimeField.setText("");
                    endTimeField.setText("");
                    maxField.setText("");
                    loadEvents(eventsArea);
                } else {
                    JOptionPane.showMessageDialog(panel, response.replace("ERROR:", ""), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Ошибка соединения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
            }
        });

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(addBtn, gbc);

        return panel;
    }

    private JPanel createReportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 45, 70));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        topPanel.setBackground(new Color(35, 45, 70));

        JLabel groupLabel = new JLabel("Выберите группу:");
        groupLabel.setForeground(new Color(255, 230, 150));
        groupLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        JComboBox<String> groupCombo = new JComboBox<>();
        groupCombo.setBackground(new Color(50, 60, 85));
        groupCombo.setForeground(Color.WHITE);
        loadGroups(groupCombo);

        JButton reportBtn = new JButton("Показать отчёт");
        reportBtn.setBackground(new Color(255, 160, 50));
        reportBtn.setForeground(Color.WHITE);
        reportBtn.addActionListener(e -> {
            String groupDisplay = (String) groupCombo.getSelectedItem();
            int groupId = extractId(groupDisplay);
            AttendanceTable.showReport(connection, groupId);
        });

        JButton statsBtn = new JButton("Статистика");
        statsBtn.setBackground(new Color(100, 150, 200));
        statsBtn.setForeground(Color.WHITE);
        statsBtn.addActionListener(e -> {
            String groupDisplay = (String) groupCombo.getSelectedItem();
            int groupId = extractId(groupDisplay);
            showGroupStatistics(groupId);
        });

        topPanel.add(groupLabel);
        topPanel.add(groupCombo);
        topPanel.add(reportBtn);
        topPanel.add(statsBtn);


        panel.add(topPanel, BorderLayout.NORTH);

        return panel;
    }

    private void showGroupStatistics(int groupId) {
        try {
            String response = connection.sendCommand("GET_ATTENDANCE_REPORT:" + groupId);
            if (!response.startsWith("REPORT:")) {
                JOptionPane.showMessageDialog(this, "Не удалось получить данные");
                return;
            }

            String data = response.substring(7);
            if (data.equals("Нет детей в группе") || data.equals("Нет данных о посещаемости")) {
                JOptionPane.showMessageDialog(this, data);
                return;
            }

            int totalPresent = 0;
            int totalAbsent = 0;
            int totalSick = 0;
            int totalParentRequest = 0;
            int childCount = 0;

            for (String entry : data.split("\\|")) {
                if (!entry.isEmpty()) {
                    String[] parts = entry.split(";");
                    if (parts.length == 7) {
                        totalPresent += Integer.parseInt(parts[2]);
                        totalAbsent += Integer.parseInt(parts[3]);
                        totalSick += Integer.parseInt(parts[4]);
                        totalParentRequest += Integer.parseInt(parts[5]);
                        childCount++;
                    }
                }
            }

            int totalDays = totalPresent + totalAbsent + totalSick + totalParentRequest;
            double overallAttendance = totalDays > 0 ? (totalPresent * 100.0 / totalDays) : 0;

            StringBuilder stats = new StringBuilder();
            stats.append("СТАТИСТИКА ПОСЕЩАЕМОСТИ\n\n");
            stats.append("Группа: ").append(groupId).append("\n");
            stats.append("Детей в группе: ").append(childCount).append("\n");
            stats.append("Общая посещаемость: ").append(String.format("%.1f%%", overallAttendance)).append("\n\n");
            stats.append("Распределение пропусков:\n");
            stats.append("• По болезни: ").append(totalSick).append(" дней\n");
            stats.append("• По заявлению родителей: ").append(totalParentRequest).append(" дней\n");
            stats.append("• Без уважительной причины: ").append(totalAbsent).append(" дней\n");

            JOptionPane.showMessageDialog(this, stats.toString(), "Статистика посещаемости", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
        }
    }

    private JPanel createSchedulePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(35, 45, 70));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JComboBox<String> groupCombo = new JComboBox<>();
        groupCombo.setBackground(new Color(50, 60, 85));
        groupCombo.setForeground(Color.WHITE);

        JComboBox<String> teacherCombo = new JComboBox<>();
        teacherCombo.setBackground(new Color(50, 60, 85));
        teacherCombo.setForeground(Color.WHITE);

        JComboBox<String> roomCombo = new JComboBox<>();
        roomCombo.setBackground(new Color(50, 60, 85));
        roomCombo.setForeground(Color.WHITE);

        JComboBox<String> activityCombo = new JComboBox<>();
        activityCombo.setBackground(new Color(50, 60, 85));
        activityCombo.setForeground(Color.WHITE);

        JComboBox<String> dayCombo = new JComboBox<>(new String[]{"Понедельник", "Вторник", "Среда", "Четверг", "Пятница"});
        dayCombo.setBackground(new Color(50, 60, 85));
        dayCombo.setForeground(Color.WHITE);

        JTextField startTimeField = new JTextField(5);
        styleTextField(startTimeField);
        JTextField durationField = new JTextField(5);
        styleTextField(durationField);

        loadGroups(groupCombo);
        loadTeachers(teacherCombo);
        loadRooms(roomCombo);
        loadActivities(activityCombo);

        int row = 0;
        addScheduleField(panel, "Группа:", groupCombo, gbc, row++);
        addScheduleField(panel, "Название занятия:", activityCombo, gbc, row++);
        addScheduleField(panel, "Учитель:", teacherCombo, gbc, row++);
        addScheduleField(panel, "Кабинет:", roomCombo, gbc, row++);
        addScheduleField(panel, "День недели:", dayCombo, gbc, row++);
        addScheduleField(panel, "Время начала (ЧЧ:ММ):", startTimeField, gbc, row++);
        addScheduleField(panel, "Длительность (мин):", durationField, gbc, row++);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        buttonPanel.setBackground(new Color(35, 45, 70));

        JButton createBtn = new JButton("Добавить урок");
        createBtn.setBackground(new Color(255, 160, 50));
        createBtn.setForeground(Color.WHITE);
        createBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        createBtn.addActionListener(e -> {
            try {
                String groupDisplay = (String) groupCombo.getSelectedItem();
                int groupId = extractId(groupDisplay);

                String activityDisplay = (String) activityCombo.getSelectedItem();
                String activityName = extractName(activityDisplay);

                String teacherDisplay = (String) teacherCombo.getSelectedItem();
                int teacherId = extractId(teacherDisplay);

                String roomDisplay = (String) roomCombo.getSelectedItem();
                int roomId = extractId(roomDisplay);

                int dayOfWeek = dayCombo.getSelectedIndex() + 1;
                String startTime = startTimeField.getText();
                int duration = Integer.parseInt(durationField.getText());

                String command = "CREATE_SCHEDULE:" + groupId + ":" + activityName + ":" +
                        teacherId + ":" + roomId + ":" + dayOfWeek + ":" +
                        startTime + ":" + duration;

                String response = connection.sendCommand(command);
                JOptionPane.showMessageDialog(panel, response);

                if (response.startsWith("OK")) {
                    startTimeField.setText("");
                    durationField.setText("");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Ошибка: " + ex.getMessage());
            }
        });

        JButton publishAllBtn = new JButton("Опубликовать всё расписание");
        publishAllBtn.setBackground(new Color(100, 150, 200));
        publishAllBtn.setForeground(Color.WHITE);
        publishAllBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        publishAllBtn.addActionListener(e -> {
            try {
                String groupDisplay = (String) groupCombo.getSelectedItem();
                int groupId = extractId(groupDisplay);

                int confirm = JOptionPane.showConfirmDialog(panel,
                        "Опубликовать все черновики расписания для группы " + groupId + "?\nСтарое расписание будет архивировано.",
                        "Подтверждение публикации",
                        JOptionPane.YES_NO_OPTION);

                if (confirm == JOptionPane.YES_OPTION) {
                    String response = connection.sendCommand("PUBLISH_SCHEDULE:" + groupId);
                    JOptionPane.showMessageDialog(panel, response);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Ошибка: " + ex.getMessage());
            }
        });

        buttonPanel.add(createBtn);
        buttonPanel.add(publishAllBtn);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        return panel;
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

    private void loadGroups(JComboBox<String> combo) {
        try {
            String response = connection.sendCommand("GET_GROUPS_LIST:");
            if (response.startsWith("GROUPS:")) {
                String data = response.substring(7);
                for (String group : data.split("\\|")) {
                    if (!group.isEmpty()) {
                        combo.addItem(group);
                    }
                }
            }
        } catch (Exception e) {
            combo.addItem("Ошибка загрузки");
        }
    }

    private void loadTeachers(JComboBox<String> combo) {
        try {
            String response = connection.sendCommand("GET_TEACHERS_LIST:");
            if (response.startsWith("TEACHERS:")) {
                String data = response.substring(9);
                for (String teacher : data.split("\\|")) {
                    if (!teacher.isEmpty()) {
                        combo.addItem(teacher);
                    }
                }
            }
        } catch (Exception e) {
            combo.addItem("Ошибка загрузки");
        }
    }

    private void loadRooms(JComboBox<String> combo) {
        try {
            String response = connection.sendCommand("GET_ROOMS_LIST:");
            if (response.startsWith("ROOMS:")) {
                String data = response.substring(6);
                for (String room : data.split("\\|")) {
                    if (!room.isEmpty()) {
                        combo.addItem(room);
                    }
                }
            }
        } catch (Exception e) {
            combo.addItem("Ошибка загрузки");
        }
    }

    private void loadActivities(JComboBox<String> combo) {
        try {
            String response = connection.sendCommand("GET_ACTIVITIES_LIST:");
            if (response.startsWith("ACTIVITIES:")) {
                String data = response.substring(11);
                for (String activity : data.split("\\|")) {
                    if (!activity.isEmpty()) {
                        combo.addItem(activity);
                    }
                }
            }
        } catch (Exception e) {
            combo.addItem("Ошибка загрузки");
        }
    }

    private int extractId(String display) {
        if (display.startsWith("Группа ")) {
            return Integer.parseInt(display.substring(7));
        }
        if (display.contains("(ID: ")) {
            String[] parts = display.split("\\(ID: ");
            return Integer.parseInt(parts[1].replace(")", ""));
        }
        String[] parts = display.split(" - ");
        return Integer.parseInt(parts[0]);
    }

    private String extractName(String display) {
        String[] parts = display.split(" - ");
        return parts.length > 1 ? parts[1] : display;
    }

    private void addScheduleField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(255, 230, 150));
        panel.add(lbl, gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }


    private JPanel createEventsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel addPanel = createAddEventPanel();
        panel.add(addPanel, BorderLayout.NORTH);

        JPanel listPanel = createEventsListPanel();
        panel.add(listPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createEventsListPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200)),
                "Список мероприятий",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12),
                new Color(255, 215, 0)
        ));

        JTextArea eventsArea = new JTextArea();
        eventsArea.setEditable(false);
        eventsArea.setBackground(new Color(45, 55, 80));
        eventsArea.setForeground(Color.WHITE);

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.addActionListener(e -> loadEvents(eventsArea));

        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(eventsArea), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createEventRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JTextArea requestsArea = new JTextArea();
        requestsArea.setEditable(false);
        requestsArea.setBackground(new Color(45, 55, 80));
        requestsArea.setForeground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton refreshBtn = new JButton("Обновить");
        JButton approveBtn = new JButton("Одобрить");
        JButton rejectBtn = new JButton("Отклонить");

        refreshBtn.addActionListener(e -> loadEventRequests(requestsArea));
        approveBtn.addActionListener(e -> updateRequestStatus(requestsArea, "approved"));
        rejectBtn.addActionListener(e -> updateRequestStatus(requestsArea, "rejected"));

        buttonPanel.add(refreshBtn);
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(requestsArea), BorderLayout.CENTER);

        return panel;
    }

    private void loadEventRequests(JTextArea area) {
        try {
            String response = connection.sendCommand("GET_EVENT_REQUESTS:");
            if (response.startsWith("REQUESTS:")) {
                String data = response.substring(9);
                if (data.isEmpty()) {
                    area.setText("Нет заявок");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("ID\tМероприятие\t\tРебёнок\t\tДата заявки\t\tСтатус\n");
                    sb.append("-".repeat(145)).append("\n");
                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 5) {
                                sb.append(parts[0]).append("\t")
                                        .append(parts[1]).append("\t")
                                        .append(parts[2]).append("\t")
                                        .append(parts[3], 0, 10).append("\t")
                                        .append(parts[4]).append("\n");
                            }
                        }
                    }
                    area.setText(sb.toString());
                }
            } else {
                area.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            area.setText("Ошибка соединения");
        }
    }

    private void updateRequestStatus(JTextArea area, String status) {
        String idStr = JOptionPane.showInputDialog(this, "Введите ID заявки:");
        if (idStr != null && !idStr.isEmpty()) {
            try {
                int id = Integer.parseInt(idStr);
                String response = connection.sendCommand("UPDATE_REQUEST_STATUS:" + id + ":" + status);
                JOptionPane.showMessageDialog(this, response);
                loadEventRequests(area);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Ошибка: " + ex.getMessage());
            }
        }
    }

    private void loadEvents(JTextArea area) {
        try {
            String response = connection.sendCommand("GET_ALL_EVENTS:");
            if (response.startsWith("EVENTS:")) {
                String data = response.substring(7);
                if (data.isEmpty()) {
                    area.setText("Мероприятий пока нет");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("СПИСОК МЕРОПРИЯТИЙ\n");
                    sb.append("=".repeat(95)).append("\n");
                    sb.append(String.format("%-5s %-30s %-42s %-42s %-40s %-8s\n",
                            "ID", "Название", "Тип", "Дата", "Время", "Макс."));
                    sb.append("-".repeat(185)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length >= 9) {
                                String id = parts[0];
                                String name = truncate(parts[1], 28);
                                String type = parts[2].equals("excursion") ? "Экскурсия" : "Кружок";
                                String date = parts[5];
                                String startTime = parts[6];
                                String endTime = parts[7];
                                String max = parts[8];

                                sb.append(String.format("%-5s %-30s %-35s %-36s %-36s %-8s\n",
                                        id, name, type, date, startTime + "-" + endTime, max));
                            }
                        }
                    }
                    sb.append("=".repeat(95));
                    area.setText(sb.toString());
                }
            } else {
                area.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            area.setText("Ошибка загрузки: " + ex.getMessage());
        }
    }

    private void addField(JPanel panel, String label, JComponent field, GridBagConstraints gbc, int row) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        JLabel lbl = new JLabel(label);
        lbl.setForeground(new Color(255, 230, 150));
        panel.add(lbl, gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private JPanel createRequestsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(35, 45, 70));

        JTextArea requestsArea = new JTextArea();
        requestsArea.setEditable(false);
        requestsArea.setBackground(new Color(45, 55, 80));
        requestsArea.setForeground(Color.WHITE);
        requestsArea.setFont(new Font("Courier New", Font.PLAIN, 13));

        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(new Color(35, 45, 70));

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.addActionListener(e -> loadRequests(requestsArea));

        JButton approveBtn = new JButton("Одобрить");
        approveBtn.setBackground(new Color(60, 150, 60));
        approveBtn.setForeground(Color.WHITE);
        approveBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(panel, "Введите ID заявки для одобрения:");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    int id = Integer.parseInt(idStr);
                    String response = connection.sendCommand("APPROVE_REQUEST:" + id);
                    if (response.startsWith("OK")) {
                        JOptionPane.showMessageDialog(panel, response, "Успех", JOptionPane.INFORMATION_MESSAGE);
                        loadRequests(requestsArea);
                    } else {
                        JOptionPane.showMessageDialog(panel, response.replace("ERROR:", ""), "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Введите корректный ID заявки", "Ошибка", JOptionPane.ERROR_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(panel, "Ошибка соединения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        JButton rejectBtn = new JButton("Отклонить");
        rejectBtn.setBackground(new Color(180, 60, 60));
        rejectBtn.setForeground(Color.WHITE);
        rejectBtn.addActionListener(e -> {
            String idStr = JOptionPane.showInputDialog(panel, "Введите ID заявки для отклонения:");
            if (idStr != null && !idStr.isEmpty()) {
                try {
                    int id = Integer.parseInt(idStr);
                    String response = connection.sendCommand("REJECT_REQUEST:" + id);
                    if (response.startsWith("OK")) {
                        JOptionPane.showMessageDialog(panel, response, "Успех", JOptionPane.INFORMATION_MESSAGE);
                        loadRequests(requestsArea);
                    } else {
                        JOptionPane.showMessageDialog(panel, response.replace("ERROR:", ""), "Ошибка", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (NumberFormatException ex) {
                    JOptionPane.showMessageDialog(panel, "Введите корректный ID заявки", "Ошибка", JOptionPane.ERROR_MESSAGE);
                } catch (IOException | ClassNotFoundException ex) {
                    JOptionPane.showMessageDialog(panel, "Ошибка соединения: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        buttonPanel.add(refreshBtn);
        buttonPanel.add(approveBtn);
        buttonPanel.add(rejectBtn);

        panel.add(buttonPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(requestsArea), BorderLayout.CENTER);

        return panel;
    }

    private void loadRequests(JTextArea area) {
        try {
            String response = connection.sendCommand("GET_PENDING_REQUESTS:");
            if (response.startsWith("REQUESTS:")) {
                String data = response.substring(9);
                if (data.isEmpty()) {
                    area.setText("Нет новых заявок на регистрацию");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("ЗАЯВКИ НА РЕГИСТРАЦИЮ\n");
                    sb.append("=".repeat(80)).append("\n");
                    sb.append(String.format("%-5s %-30s %-15s %-15s %s\n", "ID", "ФИО", "Логин", "Телефон", "Роль"));
                    sb.append("-".repeat(80)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length >= 5) {
                                String id = parts[0];
                                String fullName = parts[1];
                                String login = parts[2];
                                String email = parts[3];
                                String role = parts[4];

                                sb.append(String.format("%-5s %-25s %-15s %-25s %s\n",
                                        id,
                                        truncate(fullName, 23),
                                        login,
                                        truncate(email, 23),
                                        getRoleName(role)));
                            }
                        }
                    }
                    sb.append("=".repeat(80));
                    area.setText(sb.toString());
                }
            } else {
                area.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            area.setText("Ошибка соединения: " + ex.getMessage());
        }
    }

    private String truncate(String str, int maxLength) {
        if (str == null) return "";
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 3) + "...";
    }


    private void loadUsers(JTextArea area) {
        try {
            String response = connection.sendCommand("GET_USERS:");
            if (response.startsWith("USERS:")) {
                String data = response.substring(6);
                if (data.isEmpty()) {
                    area.setText("Нет зарегистрированных пользователей");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("СПИСОК ПОЛЬЗОВАТЕЛЕЙ СИСТЕМЫ\n");
                    sb.append("=".repeat(60)).append("\n");
                    sb.append(String.format("%-30s %-25s %s\n", "Логин", "Роль", "Статус"));
                    sb.append("-".repeat(100)).append("\n");

                    for (String user : data.split(";")) {
                        if (!user.isEmpty()) {
                            String[] parts = user.split("\\(");
                            String login = parts[0];
                            String role = parts[1].replace(")", "");

                            String status = "Активен";
                            sb.append(String.format("%-20s %-25s %s\n", login, getRoleName(role), status));
                        }
                    }
                    sb.append("=".repeat(60));
                    area.setText(sb.toString());
                }
            } else {
                area.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            area.setText("Ошибка соединения: " + ex.getMessage());
        }
    }

    private String getRoleName(String role) {
        switch (role) {
            case "ADMIN": return "Администратор";
            case "TEACHER": return "Воспитатель";
            case "PARENT": return "Родитель";
            default: return role;
        }
    }

    private JPanel createPaymentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTextArea paymentsArea = new JTextArea();
        paymentsArea.setEditable(false);
        paymentsArea.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        paymentsArea.setBackground(new Color(35, 45, 70));
        paymentsArea.setForeground(Color.WHITE);

        JButton refreshBtn = new JButton("Обновить");
        refreshBtn.setBackground(new Color(60, 80, 100));
        refreshBtn.setForeground(Color.WHITE);
        refreshBtn.setFocusPainted(false);
        refreshBtn.addActionListener(e -> loadAllPayments(paymentsArea));

        panel.add(refreshBtn, BorderLayout.NORTH);
        panel.add(new JScrollPane(paymentsArea), BorderLayout.CENTER);

        return panel;
    }

    private void loadAllPayments(JTextArea area) {
        try {
            String response = connection.sendCommand("GET_ALL_PAYMENTS:");
            if (response.startsWith("PAYMENTS:")) {
                String data = response.substring(9);
                if (data.isEmpty()) {
                    area.setText("Платежей пока нет");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("ВСЕ ПЛАТЕЖИ\n");
                    sb.append("=".repeat(95)).append("\n");
                    sb.append(String.format("%-5s %-50s %-25s %-30s %-30s %-10s\n",
                            "ID", "Ребёнок", "Сумма", "Период", "Дата", "Статус"));
                    sb.append("-".repeat(170)).append("\n");

                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 6) {
                                String id = parts[0];
                                String childName = truncate(parts[1], 40);
                                String amount = parts[2] + " BYN";
                                String period = parts[3];
                                String date = parts[4].length() >= 10 ? parts[4].substring(0, 10) : parts[4];
                                String status = parts[5];

                                String statusText = status.equals("completed") ? "Оплачен" : status;

                                sb.append(String.format("%-5s %-40s %-25s %-25s %-22s %-10s\n",
                                        id, childName, amount, period, date, statusText));
                            }
                        }
                    }
                    sb.append("=".repeat(95));
                    area.setText(sb.toString());
                }
            } else {
                area.setText("Ошибка: " + response);
            }
        } catch (Exception ex) {
            area.setText("Ошибка соединения: " + ex.getMessage());
        }
    }
}