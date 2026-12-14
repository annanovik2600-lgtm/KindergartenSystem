package views;

import client.ClientConnection;
import views.AttendanceView;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import models.Parent;
import models.Teacher;
public class DashboardView extends JFrame {
    private ClientConnection connection;
    private String role;
    private int userId;
    private int groupId;
    private int childId;
    private JTabbedPane tabbedPane;

    public DashboardView(ClientConnection connection, String role, int userId, int groupId, int childId) {
        this.connection = connection;
        this.role = role;
        this.userId = userId;
        this.groupId = groupId;
        this.childId = childId;

        setTitle("Система управления услугами ДОУ — Главная");
        setSize(1000, 900);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(25, 35, 60));

        JPanel leftPanel = createLeftPanel();
        leftPanel.setPreferredSize(new Dimension(300, getHeight()));
        mainPanel.add(leftPanel, BorderLayout.WEST);

        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(new Color(35, 45, 70));
        tabbedPane.setForeground(Color.WHITE);
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        if (role.equals("TEACHER")) {
            tabbedPane.addTab("Расписание", new TeacherSchedulePanel(connection, groupId));
            tabbedPane.addTab("Посещаемость", new AttendanceView(connection, groupId));
            tabbedPane.addTab("Сообщения родителей", new TeacherNotificationsPanel(connection));
            this.groupId = groupId;
        } else if (role.equals("PARENT")) {
            int realGroupId = getGroupIdFromChild(childId);
            tabbedPane.addTab("Расписание", new ParentSchedulePanel(connection, childId, realGroupId));
            tabbedPane.addTab("Пропуски", new AbsencesPanel(connection, childId));
            tabbedPane.addTab("Оплата", new PaymentView(connection, childId));
            tabbedPane.addTab("Мероприятия", new ParentEventsPanel(connection, childId));
            tabbedPane.addTab("Мои заявки", new ParentRequestsPanel(connection, childId));
            tabbedPane.addTab("Сообщить об отсутствии", new ParentAbsencePanel(connection, childId));
            this.groupId = realGroupId;
        }

        mainPanel.add(tabbedPane, BorderLayout.CENTER);

        JPanel bottomPanel = createBottomPanel();
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel);
    }

    private JPanel createLeftPanel() {
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(30, 40, 65));
        leftPanel.setBorder(new EmptyBorder(20, 15, 20, 15));

        JPanel topLeftPanel = new JPanel(new BorderLayout());
        topLeftPanel.setBackground(new Color(30, 40, 65));
        topLeftPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        JLabel avatarLabel = new JLabel("👤", JLabel.CENTER);
        avatarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 48));
        avatarLabel.setForeground(new Color(255, 215, 0));
        topLeftPanel.add(avatarLabel, BorderLayout.NORTH);

        JLabel welcomeLabel = new JLabel("Личный кабинет", JLabel.CENTER);
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        welcomeLabel.setForeground(new Color(255, 215, 0));
        topLeftPanel.add(welcomeLabel, BorderLayout.SOUTH);

        leftPanel.add(topLeftPanel, BorderLayout.NORTH);

        JPanel infoPanel = new JPanel(new GridBagLayout());
        infoPanel.setBackground(new Color(30, 40, 65));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 5, 8, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 1;

        if (role.equals("TEACHER")) {
            loadTeacherInfo(infoPanel, gbc);
        } else if (role.equals("PARENT")) {
            loadParentInfo(infoPanel, gbc);
        }

        leftPanel.add(infoPanel, BorderLayout.CENTER);

        return leftPanel;
    }

    private int getGroupIdFromChild(int childId) {
        try {
            String response = connection.sendCommand("GET_CHILD_GROUP:" + childId);
            return Integer.parseInt(response);
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private void loadTeacherInfo(JPanel panel, GridBagConstraints gbc) {
        try {
            String response = connection.sendCommand("GET_TEACHER_INFO:" + userId);
            if (response.startsWith("TEACHER:")) {
                String[] parts = response.split(":");
                String fullName = parts[1];
                int groupId = Integer.parseInt(parts[2]);
                Teacher teacher = new Teacher(fullName, "", "", "", "", "TEACHER", "Воспитатель", 30000, String.valueOf(groupId), "первая");
                System.out.println("Создан объект: " + teacher.getInfo());

                addInfoRow(panel, gbc, "Роль:", "Воспитатель");
                addInfoRow(panel, gbc, "ФИО:", fullName);
                addInfoRow(panel, gbc, "Группа:", String.valueOf(groupId));

                this.groupId = groupId;
            }
        } catch (Exception e) {
            addInfoRow(panel, gbc, "Ошибка:", "Не удалось загрузить данные");
        }
    }

    private void loadParentInfo(JPanel panel, GridBagConstraints gbc) {
        try {
            String response = connection.sendCommand("GET_PARENT_INFO:" + userId);
            if (response.startsWith("PARENT:")) {
                String[] parts = response.split(":");
                String fullName = parts[1];
                String phone = parts[2];
                String childName = parts[3];
                String childBirth = parts[4];
                int childGroupId = Integer.parseInt(parts[5]);
                Parent parent = new Parent(fullName, phone, "", "", "", "PARENT");
                System.out.println("Создан объект: " + parent.getInfo());

                addInfoRow(panel, gbc, "Роль:", "Родитель");
                addInfoRow(panel, gbc, "ФИО:", fullName);
                addInfoRow(panel, gbc, "Телефон:", phone);
                addInfoRow(panel, gbc, "Ребёнок:", childName);
                addInfoRow(panel, gbc, "Дата рождения:", childBirth);
                addInfoRow(panel, gbc, "Группа:", String.valueOf(childGroupId));
            }
        } catch (Exception e) {
            addInfoRow(panel, gbc, "Ошибка:", "Не удалось загрузить данные");
        }
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, String label, String value) {
        JLabel labelField = new JLabel(label);
        labelField.setFont(new Font("Segoe UI", Font.BOLD, 13));
        labelField.setForeground(new Color(255, 230, 150));
        gbc.gridx = 0;
        panel.add(labelField, gbc);

        JLabel valueField = new JLabel(value);
        valueField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        valueField.setForeground(Color.WHITE);
        gbc.gridx = 1;
        panel.add(valueField, gbc);

        gbc.gridy++;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        bottomPanel.setBackground(new Color(25, 35, 60));

        JButton logoutButton = new JButton("Выйти из системы");
        logoutButton.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        logoutButton.setBackground(new Color(60, 80, 100));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        logoutButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        logoutButton.addActionListener(e -> {
            dispose();
            new LoginView().setVisible(true);
        });

        bottomPanel.add(logoutButton);
        return bottomPanel;
    }

    private class TeacherSchedulePanel extends JPanel {
        private ClientConnection connection;
        private int groupId;

        public TeacherSchedulePanel(ClientConnection connection, int groupId) {
            this.connection = connection;
            this.groupId = groupId;
            setLayout(new BorderLayout());
            setBackground(new Color(45, 55, 80));

            JTextArea scheduleArea = new JTextArea();
            scheduleArea.setEditable(false);
            scheduleArea.setBackground(new Color(35, 45, 70));
            scheduleArea.setForeground(Color.WHITE);
            scheduleArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            loadSchedule(scheduleArea);

            add(new JScrollPane(scheduleArea), BorderLayout.CENTER);
        }

        private void loadSchedule(JTextArea area) {
            try {
                String response = connection.sendCommand("GET_SCHEDULE_BY_GROUP:" + groupId);

                boolean hasNew = response.startsWith("SCHEDULE_NEW:");
                String data = hasNew ? response.substring(12) : response.substring(9);

                if (data.startsWith("ERROR")) {
                    area.setText("Ошибка: " + data);
                    return;
                }

                StringBuilder sb = new StringBuilder();

                if (hasNew) {
                    sb.append("НОВОЕ РАСПИСАНИЕ! \n\n");
                    JOptionPane.showMessageDialog(this, "Расписание для вашей группы было обновлено администратором!");
                }

                sb.append("Расписание занятий группы ").append(groupId).append(":\n\n");

                for (String entry : data.split("\\|")) {
                    if (!entry.isEmpty()) {
                        String[] parts = entry.split(";");
                        if (parts.length >= 3) {
                            String time = parts[1];
                            if (time.length() > 5) time = time.substring(0, 5);
                            sb.append("• ").append(parts[0])
                                    .append(" в ").append(time)
                                    .append(" (").append(parts[2]).append(")");
                            if (parts.length >= 4 && parts[3].equals("true")) {
                                sb.append(" ");
                            }
                            sb.append("\n");
                        }
                    }
                }

                area.setText(sb.toString());

            } catch (Exception ex) {
                area.setText("Ошибка загрузки расписания: " + ex.getMessage());
            }
        }
    }

    private class ParentSchedulePanel extends JPanel {
        private int childId;
        private int groupId;
        private ClientConnection connection;

        public ParentSchedulePanel(ClientConnection connection, int childId, int groupId) {
            this.connection = connection;
            this.childId = childId;
            this.groupId = groupId;
            setLayout(new BorderLayout());
            setBackground(new Color(45, 55, 80));

            JTextArea scheduleArea = new JTextArea();
            scheduleArea.setEditable(false);
            scheduleArea.setBackground(new Color(35, 45, 70));
            scheduleArea.setForeground(Color.WHITE);
            scheduleArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));

            loadSchedule(scheduleArea);

            add(new JScrollPane(scheduleArea), BorderLayout.CENTER);
        }

        private void loadSchedule(JTextArea area) {

            try {
                String response = connection.sendCommand("GET_SCHEDULE_BY_CHILD:" + childId);

                boolean hasNew = response.startsWith("SCHEDULE_NEW:");
                String data;

                if (hasNew) {
                    data = response.substring(12);
                } else if (response.startsWith("SCHEDULE:")) {
                    data = response.substring(9);
                } else {
                    area.setText("Ошибка: неизвестный формат ответа");
                    return;
                }

                if (data.startsWith("ERROR")) {
                    area.setText("Ошибка: " + data);
                    return;
                }

                StringBuilder[] days = new StringBuilder[6];
                for (int i = 1; i <= 5; i++) {
                    days[i] = new StringBuilder();
                }

                String[] dayNames = {"", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница"};

                for (String entry : data.split("\\|")) {
                    if (!entry.isEmpty()) {
                        String[] parts = entry.split(";");
                        if (parts.length >= 5) {
                            String name = parts[0];
                            String time = parts[1];
                            if (time.length() > 5) time = time.substring(0, 5);
                            String teacher = parts[2];
                            boolean isNew = parts[3].equals("true");
                            int dayOfWeek = Integer.parseInt(parts[4]);
                            int roomId = Integer.parseInt(parts[5]);

                            if (dayOfWeek >= 1 && dayOfWeek <= 5) {
                                days[dayOfWeek].append("   • ").append(name)
                                        .append(" в ").append(time)
                                        .append(" (каб. ").append(roomId)
                                        .append(", ").append(teacher).append(")");
                                if (isNew) days[dayOfWeek].append(" ");
                                days[dayOfWeek].append("\n");
                            }
                        }
                    }
                }

                StringBuilder sb = new StringBuilder();

                if (hasNew) {
                    JOptionPane.showMessageDialog(this, "Расписание было обновлено администратором!");
                }
                sb.append("Расписание занятий вашего ребёнка (группа ").append(groupId).append("):\n\n");

                for (int i = 1; i <= 5; i++) {
                    if (days[i].length() > 0) {
                        sb.append(dayNames[i]).append(":\n");
                        sb.append(days[i]);
                        sb.append("\n");
                    }
                }

                if (sb.length() == 0) {
                    sb.append("Нет занятий на эту неделю");
                }

                area.setText(sb.toString());

                if (hasNew) {
                    connection.sendCommand("MARK_SCHEDULE_VIEWED:1");
                }

            } catch (Exception ex) {
                area.setText("Ошибка загрузки расписания: " + ex.getMessage());
                ex.printStackTrace();
            }
        }
    }
}