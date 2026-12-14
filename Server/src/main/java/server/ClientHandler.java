package server;
import observer.SchedulePublisher;
import models.ScheduleEntry;
import observer.TeacherObserver;
import observer.ParentObserver;
import strategy.RoomConflictStrategy;
import strategy.TeacherConflictStrategy;
import strategy.ScheduleValidator;
import java.util.Locale;

import java.io.*;
import java.net.*;
import java.sql.*;
import java.util.*;

public class ClientHandler implements Runnable {
    private Socket clientSocket;
    private DatabaseConnection db;
    private ObjectInputStream in;
    private ObjectOutputStream out;
    private int userId = -1;

    public ClientHandler(Socket socket, DatabaseConnection db) {
        this.clientSocket = socket;
        this.db = db;
    }

    @Override
    public void run() {
        try {

            out = new ObjectOutputStream(clientSocket.getOutputStream());
            in = new ObjectInputStream(clientSocket.getInputStream());

            while (true) {
                String command = (String) in.readObject();
                System.out.println("[" + Thread.currentThread().getName() + "] Получена команда: " + command);

                String response = processCommand(command);
                System.out.println("Ответ сервера: " + response);
                out.writeObject(response);
                out.flush();

                if (command.equals("EXIT")) {
                    break;
                }
            }

        } catch (EOFException e) {
            System.out.println("Клиент отключился");
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Ошибка при обработке клиента: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (clientSocket != null) clientSocket.close();
            } catch (IOException e) {}
        }
    }

    private String processCommand(String command) {
        if (command.startsWith("LOGIN:")) {
            String[] parts = command.split(":");
            if (parts.length == 3) {
                return checkLogin(parts[1], parts[2]);
            }
            return "ERROR: Неверный формат команды";
        } else if (command.startsWith("GET_USERS:")) {
            return getUsers();
        }
        else if (command.startsWith("GET_TEACHER_GROUP:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                try {
                    int userId = Integer.parseInt(parts[1]);
                    return getTeacherGroup(userId);
                } catch (NumberFormatException e) {
                    return "ERROR: Неверный ID пользователя";
                }
            }
            return "ERROR: Неверный формат команды";
        } else if (command.startsWith("GET_PARENT_CHILD:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                try {
                    int userId = Integer.parseInt(parts[1]);
                    return getParentChild(userId);
                } catch (NumberFormatException e) {
                    return "ERROR: Неверный ID пользователя";
                }
            }
            return "ERROR: Неверный формат команды";
        }
        else if (command.startsWith("GET_CHILD_PAYMENTS:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getChildPayments(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("MAKE_PAYMENT:")) {
            return makePayment(command);
        } else if (command.startsWith("GET_ADDITIONAL_SERVICES:")) {
            return getAdditionalServices();
        }
        else if (command.startsWith("GET_TEACHER_INFO:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getTeacherInfo(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("GET_PARENT_INFO:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getParentInfo(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("ADD_ABSENCE_NOTIFICATION:")) {
            return addAbsenceNotification(command);
        } else if (command.startsWith("GET_PENDING_NOTIFICATIONS:")) {
            return getPendingNotifications();
        } else if (command.startsWith("UPDATE_NOTIFICATION_STATUS:")) {
            String[] parts = command.split(":");
            if (parts.length == 3) {
                return updateNotificationStatus(Integer.parseInt(parts[1]), parts[2]);
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("GET_CHILD_NOTIFICATIONS:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getChildNotifications(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("GET_GROUPS_LIST:")) {
            return getGroupsList();
        } else if (command.startsWith("GET_TEACHERS_LIST:")) {
            return getTeachersList();
        } else if (command.startsWith("GET_ROOMS_LIST:")) {
            return getRoomsList();
        } else if (command.startsWith("GET_ACTIVITIES_LIST:")) {
            return getActivitiesList();
        }
        else if (command.startsWith("REGISTER_REQUEST:")) {
            return registerRequest(command);
        } else if (command.startsWith("GET_PENDING_REQUESTS:")) {
            return getPendingRequests();
        } else if (command.startsWith("APPROVE_REQUEST:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return approveRequest(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("ADD_EVENT:")) {
            return addEvent(command);
        } else if (command.startsWith("GET_ALL_EVENTS:")) {
            return getAllEvents();
        } else if (command.startsWith("GET_ACTIVE_EVENTS:")) {
            return getActiveEvents();
        } else if (command.startsWith("REQUEST_EVENT:")) {
            String[] parts = command.split(":");
            if (parts.length == 3) {
                return requestEvent(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]));
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("GET_EVENT_REQUESTS:")) {
            return getEventRequests();
        } else if (command.startsWith("UPDATE_REQUEST_STATUS:")) {
            String[] parts = command.split(":");
            if (parts.length == 3) {
                return updateRequestStatus(Integer.parseInt(parts[1]), parts[2]);
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("GET_CHILD_REQUESTS:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getChildRequests(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("CREATE_SCHEDULE:")) {
            return createSchedule(command);
        }
        else if (command.startsWith("GET_GROUP_CHILDREN:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getGroupChildren(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("SAVE_ATTENDANCE:")) {
            return saveAttendance(command);
        } else if (command.startsWith("GET_CHILD_ABSENCES:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getChildAbsences(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("GET_ALL_PAYMENTS:")) {
            return getAllPayments();
        }
        else if (command.startsWith("GET_PENDING_REQUESTS:")) {
            return getPendingRequests();
        } else if (command.startsWith("APPROVE_REQUEST:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return approveRequest(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        } else if (command.startsWith("REJECT_REQUEST:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return rejectRequest(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("GET_SCHEDULE_BY_GROUP:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                try {
                    int groupId = Integer.parseInt(parts[1]);
                    return getScheduleByGroup(groupId, this.userId);  // ← передаём userId
                } catch (NumberFormatException e) {
                    return "ERROR: Неверный ID группы";
                }
            }
            return "ERROR: Неверный формат команды";
        }
        else if (command.startsWith("PUBLISH_SCHEDULE:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                try {
                    int groupId = Integer.parseInt(parts[1]);
                    return publishSchedule(groupId);
                } catch (NumberFormatException e) {
                    return "ERROR: Неверный ID группы";
                }
            }
            return "ERROR: Неверный формат команды";
        }
        else if (command.startsWith("REJECT_REQUEST:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return rejectRequest(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("GET_CHILD_GROUP:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getChildGroup(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("GET_SCHEDULE_BY_CHILD:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                try {
                    int childId = Integer.parseInt(parts[1]);
                    return getScheduleByChild(childId, this.userId);  // ← передаём userId
                } catch (NumberFormatException e) {
                    return "ERROR: Неверный ID ребёнка";
                }
            }
            return "ERROR: Неверный формат команды";
        }
        else if (command.startsWith("GET_ATTENDANCE_REPORT:")) {
            String[] parts = command.split(":");
            if (parts.length == 2) {
                return getAttendanceReport(Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        else if (command.startsWith("MARK_SCHEDULE_VIEWED:")) {
            String[] parts = command.split(":");
            if (parts.length == 2 && userId != -1) {
                return markScheduleViewed(userId, Integer.parseInt(parts[1]));
            }
            return "ERROR: Неверный формат";
        }
        return "ERROR: Неизвестная команда";
    }

    private String checkLogin(String login, String password) {
        String sql = "SELECT u.id, r.name as role_name FROM users u " +
                "JOIN roles r ON u.role_id = r.id " +
                "WHERE u.login = ? AND u.password_hash = SHA2(?, 256) AND u.is_blocked = 0";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, login);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                this.userId = rs.getInt("id");
                String role = rs.getString("role_name");
                System.out.println("Успешный вход: " + login + ", роль: " + role + ", userId: " + userId);

                SchedulePublisher publisher = new SchedulePublisher(db.getConnection());

                if (role.equals("TEACHER")) {
                    int groupId = getTeacherGroupId(userId);
                    if (groupId != -1) {
                        publisher.attach(new TeacherObserver(groupId, db.getConnection()));
                        System.out.println("Воспитатель группы " + groupId + " добавлен в наблюдатели");
                    }
                } else if (role.equals("PARENT")) {
                    int groupId = getParentGroupId(userId);
                    if (groupId != -1) {
                        publisher.attach(new ParentObserver(groupId, db.getConnection()));
                        System.out.println("Родитель группы " + groupId + " добавлен в наблюдатели");
                    }
                }

                return "OK:" + role + ":" + userId;
            } else {
                return "ERROR: Неверный логин или пароль";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getChildGroup(int childId) {
        String sql = "SELECT group_id FROM children WHERE id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return String.valueOf(rs.getInt("group_id"));
            }
            return "-1";
        } catch (SQLException e) {
            return "-1";
        }
    }

    private String getAttendanceReport(int groupId) {
        String childrenSql = "SELECT COUNT(*) as total FROM children WHERE group_id = ?";
        int totalChildren = 0;
        try (PreparedStatement stmt = db.getConnection().prepareStatement(childrenSql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                totalChildren = rs.getInt("total");
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        if (totalChildren == 0) {
            return "REPORT:Нет детей в группе";
        }

        String daysSql = "SELECT COUNT(DISTINCT date) as total_days FROM attendance a " +
                "JOIN children c ON a.child_id = c.id WHERE c.group_id = ?";
        int totalDays = 0;
        try (PreparedStatement stmt = db.getConnection().prepareStatement(daysSql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                totalDays = rs.getInt("total_days");
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        if (totalDays == 0) {
            return "REPORT:Нет данных о посещаемости";
        }

        StringBuilder result = new StringBuilder("REPORT:");
        String statsSql = "SELECT c.id, c.full_name, " +
                "SUM(CASE WHEN a.status = 'present' THEN 1 ELSE 0 END) as present_count, " +
                "SUM(CASE WHEN a.status = 'absent' THEN 1 ELSE 0 END) as absent_count, " +
                "SUM(CASE WHEN a.status = 'sick' THEN 1 ELSE 0 END) as sick_count, " +
                "SUM(CASE WHEN a.status = 'parent_request' THEN 1 ELSE 0 END) as parent_request_count " +
                "FROM children c " +
                "LEFT JOIN attendance a ON c.id = a.child_id " +
                "WHERE c.group_id = ? " +
                "GROUP BY c.id, c.full_name";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(statsSql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int present = rs.getInt("present_count");
                int absent = rs.getInt("absent_count");
                int sick = rs.getInt("sick_count");
                int parentRequest = rs.getInt("parent_request_count");
                int total = present + absent + sick + parentRequest;
                double attendancePercent = total > 0 ? (present * 100.0 / total) : 0;

                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("full_name")).append(";")
                        .append(present).append(";")
                        .append(absent).append(";")
                        .append(sick).append(";")
                        .append(parentRequest).append(";")
                        .append(String.format(Locale.US, "%.1f", attendancePercent)).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private int getParentGroupId(int userId) {
        String sql = "SELECT group_id FROM children WHERE user_id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("group_id");
            }
            return -1;
        } catch (SQLException e) {
            return -1;
        }
    }

    private int getTeacherGroupId(int userId) {
        String sql = "SELECT kg.id FROM teachers t " +
                "JOIN kindergarten_groups kg ON t.id = kg.teacher_id " +
                "WHERE t.user_id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            return -1;
        } catch (SQLException e) {
            return -1;
        }
    }

    private String rejectRequest(int requestId) {
        try {
            String checkSql = "SELECT id FROM registration_requests WHERE id = ? AND status = 'PENDING'";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(checkSql)) {
                stmt.setInt(1, requestId);
                ResultSet rs = stmt.executeQuery();
                if (!rs.next()) {
                    return "ERROR: Заявка с ID " + requestId + " не найдена или уже обработана";
                }
            }

            String updateSql = "UPDATE registration_requests SET status = 'REJECTED' WHERE id = ?";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(updateSql)) {
                stmt.setInt(1, requestId);
                stmt.executeUpdate();
            }

            return "OK: Заявка отклонена";

        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getGroupChildren(int groupId) {
        StringBuilder result = new StringBuilder("CHILDREN:");
        String sql = "SELECT id, full_name FROM children WHERE group_id = ? ORDER BY full_name";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("full_name")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String createSchedule(String command) {
        String[] parts = command.split(":");
        if (parts.length != 9) {
            return "ERROR: Неверный формат команды";
        }

        try {
            int groupId = Integer.parseInt(parts[1]);
            String activityName = parts[2];
            int teacherId = Integer.parseInt(parts[3]);
            int roomId = Integer.parseInt(parts[4]);
            int dayOfWeek = Integer.parseInt(parts[5]);
            String startTime = parts[6] + ":" + parts[7];
            int duration = Integer.parseInt(parts[8]);

            ScheduleEntry newEntry = new ScheduleEntry(0, activityName, teacherId, roomId, dayOfWeek, startTime, duration);
            List<ScheduleEntry> existingEntries = getExistingSchedule(groupId);
            existingEntries.addAll(getDraftSchedule(groupId));

            ScheduleValidator validator = new ScheduleValidator();
            validator.addStrategy(new RoomConflictStrategy());
            validator.addStrategy(new TeacherConflictStrategy());

            try {
                validator.validate(newEntry, existingEntries);
            } catch (Exception e) {
                return "ERROR: Конфликт расписания: " + e.getMessage();
            }

            int activityId = getActivityIdByName(activityName);
            String insertSql = "INSERT INTO schedule (group_id, activity_id, teacher_id, room_id, day_of_week, start_time, duration, status, is_new) VALUES (?, ?, ?, ?, ?, ?, ?, 'DRAFT', FALSE)";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(insertSql)) {
                stmt.setInt(1, groupId);
                stmt.setInt(2, activityId);
                stmt.setInt(3, teacherId);
                stmt.setInt(4, roomId);
                stmt.setInt(5, dayOfWeek);
                stmt.setString(6, startTime + ":00");
                stmt.setInt(7, duration);
                stmt.executeUpdate();
            }

            return "OK: Урок добавлен в черновик расписания";

        } catch (NumberFormatException e) {
            return "ERROR: Неверный формат числа";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String addAbsenceNotification(String command) {
        String[] parts = command.split(":");
        if (parts.length != 4) {
            return "ERROR: Неверный формат";
        }

        int childId = Integer.parseInt(parts[1]);
        String date = parts[2];
        String reason = parts[3];

        String sql = "INSERT INTO parent_notifications (child_id, absence_date, reason) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            stmt.setDate(2, java.sql.Date.valueOf(date));
            stmt.setString(3, reason);
            stmt.executeUpdate();
            return "OK: Сообщение отправлено воспитателю";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getPendingNotifications() {
        StringBuilder result = new StringBuilder("NOTIFICATIONS:");
        String sql = "SELECT pn.id, c.full_name as child_name, pn.absence_date, pn.reason, pn.status " +
                "FROM parent_notifications pn " +
                "JOIN children c ON pn.child_id = c.id " +
                "WHERE pn.status = 'pending' " +
                "ORDER BY pn.absence_date DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("child_name")).append(";")
                        .append(rs.getDate("absence_date")).append(";")
                        .append(rs.getString("reason")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String updateNotificationStatus(int notificationId, String status) {
        String sql = "UPDATE parent_notifications SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, notificationId);
            stmt.executeUpdate();
            return "OK: Статус обновлён";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getChildNotifications(int childId) {
        StringBuilder result = new StringBuilder("NOTIFICATIONS:");
        String sql = "SELECT id, absence_date, reason, status FROM parent_notifications WHERE child_id = ? ORDER BY absence_date DESC";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.append(rs.getDate("absence_date")).append(";")
                        .append(rs.getString("reason")).append(";")
                        .append(rs.getString("status")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private List<ScheduleEntry> getDraftSchedule(int groupId) throws SQLException {
        List<ScheduleEntry> entries = new ArrayList<>();
        String sql = "SELECT s.activity_id, s.teacher_id, s.room_id, s.day_of_week, s.start_time, s.duration, a.name as activity_name " +
                "FROM schedule s " +
                "JOIN activities a ON s.activity_id = a.id " +
                "WHERE s.group_id = ? AND s.status = 'DRAFT'";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ScheduleEntry entry = new ScheduleEntry();
                entry.setActivityName(rs.getString("activity_name"));
                entry.setTeacherId(rs.getInt("teacher_id"));
                entry.setRoomId(rs.getInt("room_id"));
                entry.setDayOfWeek(rs.getInt("day_of_week"));
                String startTime = rs.getString("start_time");
                if (startTime != null && startTime.length() >= 5) {
                    entry.setStartTime(startTime.substring(0, 5));
                }
                entry.setDuration(rs.getInt("duration"));
                entries.add(entry);
            }
        }
        return entries;
    }

    private List<ScheduleEntry> getExistingSchedule(int groupId) throws SQLException {
        List<ScheduleEntry> entries = new ArrayList<>();
        String sql = "SELECT s.activity_id, s.teacher_id, s.room_id, s.day_of_week, s.start_time, s.duration, a.name as activity_name " +
                "FROM schedule s " +
                "JOIN activities a ON s.activity_id = a.id " +
                "WHERE s.group_id = ? AND s.status = 'PUBLISHED'";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ScheduleEntry entry = new ScheduleEntry();
                entry.setActivityName(rs.getString("activity_name"));
                entry.setTeacherId(rs.getInt("teacher_id"));
                entry.setRoomId(rs.getInt("room_id"));
                entry.setDayOfWeek(rs.getInt("day_of_week"));
                String startTime = rs.getString("start_time");
                if (startTime != null && startTime.length() >= 5) {
                    entry.setStartTime(startTime.substring(0, 5));
                } else {
                    entry.setStartTime("00:00");
                }
                entry.setDuration(rs.getInt("duration"));
                entries.add(entry);
            }
        }
        return entries;
    }

    private int getActivityIdByName(String activityName) {
        String sql = "SELECT id FROM activities WHERE name = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, activityName);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("id");
            }
            return -1;
        } catch (SQLException e) {
            return -1;
        }
    }

    private String getChildPayments(int childId) {
        StringBuilder result = new StringBuilder("PAYMENTS:");
        String sql = "SELECT amount, period, payment_date, status FROM payments WHERE child_id = ? ORDER BY payment_date DESC";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.append(rs.getDouble("amount")).append(";")
                        .append(rs.getString("period")).append(";")
                        .append(rs.getTimestamp("payment_date")).append(";")
                        .append(rs.getString("status")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String makePayment(String command) {
        String[] parts = command.split(":");
        if (parts.length != 6) {
            return "ERROR: Неверный формат команды";
        }

        int childId = Integer.parseInt(parts[1]);
        String period = parts[2];
        double amount = Double.parseDouble(parts[3]);
        String cardNumber = parts[4];
        String password = parts[5];

        if (userId == -1) {
            return "ERROR: Пользователь не авторизован";
        }

        String checkPasswordSql = "SELECT id FROM users WHERE id = ? AND password_hash = SHA2(?, 256)";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(checkPasswordSql)) {
            stmt.setInt(1, userId);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (!rs.next()) {
                return "ERROR: Неверный пароль. Операция отклонена.";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        String transactionId = "TXN" + System.currentTimeMillis();

        String sql = "INSERT INTO payments (child_id, amount, period, payment_date, status, transaction_id) VALUES (?, ?, ?, NOW(), 'completed', ?)";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            stmt.setDouble(2, amount);
            stmt.setString(3, period);
            stmt.setString(4, transactionId);
            stmt.executeUpdate();
            return "OK: Оплата успешно произведена";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getAdditionalServices() {
        StringBuilder result = new StringBuilder("SERVICES:");
        String sql = "SELECT id, name, description, price FROM additional_services";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("name")).append(";")
                        .append(rs.getString("description")).append(";")
                        .append(rs.getDouble("price")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String publishSchedule(int groupId) {
        try {
            String checkSql = "SELECT COUNT(*) FROM schedule WHERE group_id = ? AND status = 'DRAFT'";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(checkSql)) {
                stmt.setInt(1, groupId);
                ResultSet rs = stmt.executeQuery();
                rs.next();
                if (rs.getInt(1) == 0) {
                    return "ERROR: Нет черновиков расписания для публикации";
                }
            }

            String archiveSql = "UPDATE schedule SET status = 'ARCHIVED' WHERE group_id = ? AND status = 'PUBLISHED'";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(archiveSql)) {
                stmt.setInt(1, groupId);
                stmt.executeUpdate();
            }

            String publishSql = "UPDATE schedule SET status = 'PUBLISHED', is_new = TRUE WHERE group_id = ? AND status = 'DRAFT'";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(publishSql)) {
                stmt.setInt(1, groupId);
                stmt.executeUpdate();
            }

            String deleteViewsSql = "DELETE FROM schedule_views WHERE group_id = ?";
            try (PreparedStatement stmt = db.getConnection().prepareStatement(deleteViewsSql)) {
                stmt.setInt(1, groupId);
                stmt.executeUpdate();
            }

            SchedulePublisher publisher = new SchedulePublisher(db.getConnection());
            publisher.attach(new TeacherObserver(groupId, db.getConnection()));
            publisher.attach(new ParentObserver(groupId, db.getConnection()));
            publisher.publishSchedule(groupId);

            return "OK: Расписание опубликовано";

        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getGroupsList() {
        StringBuilder result = new StringBuilder("GROUPS:");
        String sql = "SELECT id, name FROM kindergarten_groups ORDER BY id";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append("Группа ").append(rs.getInt("id")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getTeachersList() {
        StringBuilder result = new StringBuilder("TEACHERS:");
        String sql = "SELECT id, full_name FROM teachers ORDER BY full_name";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(" - ")
                        .append(rs.getString("full_name")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getRoomsList() {
        StringBuilder result = new StringBuilder("ROOMS:");
        String sql = "SELECT id, name FROM rooms ORDER BY id";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(" - ")
                        .append(rs.getString("name")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getActivitiesList() {
        StringBuilder result = new StringBuilder("ACTIVITIES:");
        String sql = "SELECT id, name FROM activities ORDER BY name";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(" - ")
                        .append(rs.getString("name")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }
    private String saveAttendance(String command) {
        String[] parts = command.split(":");
        if (parts.length < 3) {
            return "ERROR: Неверный формат";
        }

        String date = parts[1];
        int markedBy = -1;

        try {
            db.getConnection().setAutoCommit(false);

            for (int i = 2; i < parts.length; i += 2) {
                int childId = Integer.parseInt(parts[i]);
                String status = parts[i + 1];

                String checkSql = "SELECT id FROM attendance WHERE child_id = ? AND date = ?";
                PreparedStatement checkStmt = db.getConnection().prepareStatement(checkSql);
                checkStmt.setInt(1, childId);
                checkStmt.setDate(2, java.sql.Date.valueOf(date));
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    String updateSql = "UPDATE attendance SET status = ? WHERE child_id = ? AND date = ?";
                    PreparedStatement updateStmt = db.getConnection().prepareStatement(updateSql);
                    updateStmt.setString(1, status);
                    updateStmt.setInt(2, childId);
                    updateStmt.setDate(3, java.sql.Date.valueOf(date));
                    updateStmt.executeUpdate();
                } else {
                    String insertSql = "INSERT INTO attendance (child_id, date, status) VALUES (?, ?, ?)";
                    PreparedStatement insertStmt = db.getConnection().prepareStatement(insertSql);
                    insertStmt.setInt(1, childId);
                    insertStmt.setDate(2, java.sql.Date.valueOf(date));
                    insertStmt.setString(3, status);
                    insertStmt.executeUpdate();
                }
            }

            db.getConnection().commit();
            db.getConnection().setAutoCommit(true);
            return "OK: Посещаемость сохранена";

        } catch (SQLException e) {
            try {
                db.getConnection().rollback();
                db.getConnection().setAutoCommit(true);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            return "ERROR: " + e.getMessage();
        }
    }

    private String getChildAbsences(int childId) {
        StringBuilder result = new StringBuilder("ABSENCES:");
        String sql = "SELECT date, status FROM attendance WHERE child_id = ? AND status != 'present' ORDER BY date DESC";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.append(rs.getDate("date")).append(";")
                        .append(rs.getString("status")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String registerRequest(String command) {
        String[] parts = command.split(":");
        System.out.println("DEBUG: Количество частей = " + parts.length);
        for (int i = 0; i < parts.length; i++) {
            System.out.println("DEBUG: parts[" + i + "] = " + parts[i]);
        }
        if (parts.length < 6) {
            return "ERROR: Неверный формат команды";
        }

        String role = parts[1];
        String login = parts[2];
        String password = parts[3];
        String fullName = parts[4];
        String email = parts[5];      // ← email из команды (noemail@temp.com)
        String phone = parts[6];      // ← телефон из команды

        try {
            if (role.equals("PARENT")) {
                if (parts.length < 10) {
                    return "ERROR: Не хватает данных о ребёнке. Получено " + parts.length + " частей";
                }
                String childName = parts[7];
                String childBirthDateStr = parts[8].trim();
                int childGroupId = Integer.parseInt(parts[9]);

                if (!childBirthDateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                    return "ERROR: Неверный формат даты";
                }
                java.sql.Date childBirthDate = java.sql.Date.valueOf(childBirthDateStr);

                // Убрали email из запроса
                String sql = "INSERT INTO registration_requests (full_name, login, password_hash, phone, role, status, child_name, child_birth_date, group_id) VALUES (?, ?, SHA2(?, 256), ?, ?, 'PENDING', ?, ?, ?)";
                PreparedStatement stmt = db.getConnection().prepareStatement(sql);
                stmt.setString(1, fullName);
                stmt.setString(2, login);
                stmt.setString(3, password);
                stmt.setString(4, phone);
                stmt.setString(5, role);
                stmt.setString(6, childName);
                stmt.setDate(7, childBirthDate);
                stmt.setInt(8, childGroupId);
                stmt.executeUpdate();

            } else if (role.equals("TEACHER")) {
                if (parts.length < 8) {
                    return "ERROR: Не хватает данных о воспитателе";
                }
                int groupId = Integer.parseInt(parts[7]);

                // Убрали email из запроса
                String sql = "INSERT INTO registration_requests (full_name, login, password_hash, phone, role, status, group_id) VALUES (?, ?, SHA2(?, 256), ?, ?, 'PENDING', ?)";
                PreparedStatement stmt = db.getConnection().prepareStatement(sql);
                stmt.setString(1, fullName);
                stmt.setString(2, login);
                stmt.setString(3, password);
                stmt.setString(4, phone);
                stmt.setString(5, role);
                stmt.setInt(6, groupId);
                stmt.executeUpdate();
            } else {
                return "ERROR: Неизвестная роль";
            }

            return "OK: Заявка отправлена администратору";

        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        } catch (IllegalArgumentException e) {
            return "ERROR: Неверный формат даты";
        }
    }

    private String getPendingRequests() {
        StringBuilder result = new StringBuilder("REQUESTS:");
        String sql = "SELECT id, full_name, login, phone, role FROM registration_requests WHERE status = 'PENDING'";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("full_name")).append(";")
                        .append(rs.getString("login")).append(";")
                        .append(rs.getString("phone")).append(";")  // ← здесь должно быть phone
                        .append(rs.getString("role")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String approveRequest(int requestId) {
        try {
            String selectSql = "SELECT * FROM registration_requests WHERE id = ?";
            PreparedStatement selectStmt = db.getConnection().prepareStatement(selectSql);
            selectStmt.setInt(1, requestId);
            ResultSet rs = selectStmt.executeQuery();

            if (!rs.next()) return "ERROR: Заявка не найдена";

            String login = rs.getString("login");
            String passwordHash = rs.getString("password_hash");
            String email = rs.getString("email");
            String role = rs.getString("role");
            String fullName = rs.getString("full_name");

            String insertUser = "INSERT INTO users (login, password_hash, role_id) VALUES (?, ?, (SELECT id FROM roles WHERE name = ?))";
            PreparedStatement userStmt = db.getConnection().prepareStatement(insertUser, Statement.RETURN_GENERATED_KEYS);
            userStmt.setString(1, login);
            userStmt.setString(2, passwordHash);
            userStmt.setString(3, role);
            userStmt.executeUpdate();

            ResultSet userRs = userStmt.getGeneratedKeys();
            int userId = userRs.next() ? userRs.getInt(1) : -1;

            if (role.equals("PARENT")) {
                String childName = rs.getString("child_name");
                java.sql.Date childBirth = rs.getDate("child_birth_date");
                int childGroupId = rs.getInt("group_id");

                String insertChild = "INSERT INTO children (full_name, birth_date, user_id, group_id) VALUES (?, ?, ?, ?)";
                PreparedStatement childStmt = db.getConnection().prepareStatement(insertChild);
                childStmt.setString(1, childName);
                childStmt.setDate(2, childBirth);
                childStmt.setInt(3, userId);
                childStmt.setInt(4, childGroupId);
                childStmt.executeUpdate();
            } else if (role.equals("TEACHER")) {
                int groupId = rs.getInt("group_id");
                String insertTeacher = "INSERT INTO teachers (full_name, user_id) VALUES (?, ?)";
                PreparedStatement teacherStmt = db.getConnection().prepareStatement(insertTeacher);
                teacherStmt.setString(1, fullName);
                teacherStmt.setString(2, email);
                teacherStmt.setInt(3, userId);
                teacherStmt.executeUpdate();

                String updateGroup = "UPDATE kindergarten_groups SET teacher_id = (SELECT id FROM teachers WHERE user_id = ?) WHERE id = ?";
                PreparedStatement groupStmt = db.getConnection().prepareStatement(updateGroup);
                groupStmt.setInt(1, userId);
                groupStmt.setInt(2, groupId);
                groupStmt.executeUpdate();
            }

            String updateSql = "UPDATE registration_requests SET status = 'APPROVED' WHERE id = ?";
            PreparedStatement updateStmt = db.getConnection().prepareStatement(updateSql);
            updateStmt.setInt(1, requestId);
            updateStmt.executeUpdate();

            return "OK: Заявка одобрена";

        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    private String getUsers() {
        StringBuilder result = new StringBuilder("USERS:");
        String sql = "SELECT login, r.name as role FROM users u " +
                "JOIN roles r ON u.role_id = r.id " +
                "WHERE u.is_blocked = 0";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getString("login")).append("(")
                        .append(rs.getString("role")).append(");");
            }
            System.out.println("getUsers вернул: " + result.toString());
            return result.toString();
        } catch (SQLException e) {
            System.err.println("SQL ошибка в getUsers: " + e.getMessage());
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    private String getTeacherInfo(int userId) {
        String sql = "SELECT t.full_name, kg.id as group_id " +
                "FROM teachers t " +
                "JOIN kindergarten_groups kg ON t.id = kg.teacher_id " +
                "WHERE t.user_id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "TEACHER:" + rs.getString("full_name") + ":" +
                        rs.getInt("group_id");
            }
            return "ERROR: Воспитатель не найден";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getAllPayments() {
        StringBuilder result = new StringBuilder("PAYMENTS:");
        String sql = "SELECT p.id, c.full_name as child_name, p.amount, p.period, p.payment_date, p.status " +
                "FROM payments p " +
                "JOIN children c ON p.child_id = c.id " +
                "ORDER BY p.payment_date DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("child_name")).append(";")
                        .append(rs.getDouble("amount")).append(";")
                        .append(rs.getString("period")).append(";")
                        .append(rs.getTimestamp("payment_date")).append(";")
                        .append(rs.getString("status")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getParentInfo(int userId) {
        String sql = "SELECT u.full_name, u.phone, c.full_name as child_name, " +
                "c.birth_date as child_birth, c.group_id " +
                "FROM users u " +
                "JOIN children c ON u.id = c.user_id " +
                "WHERE u.id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String fullName = rs.getString("full_name");
                if (fullName == null) fullName = "Не указано";
                String phone = rs.getString("phone");
                if (phone == null) phone = "Не указан";
                return "PARENT:" + rs.getString("full_name") + ":" +
                        rs.getString("phone") + ":" +
                        rs.getString("child_name") + ":" +
                        rs.getDate("child_birth") + ":" +
                        rs.getInt("group_id");
            }
            return "ERROR: Родитель не найден";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String addEvent(String command) {
        String[] parts = command.split(":");

        // Время может содержать двоеточие, поэтому собираем его из двух частей
        // Формат команды: ADD_EVENT:name:type:description:location:date:startHours:startMinutes:endHours:endMinutes:maxParticipants
        if (parts.length < 11) {
            return "ERROR: Неверный формат команды. Ожидается 10 параметров, получено " + (parts.length - 1);
        }

        try {
            String name = parts[1];
            String type = parts[2];
            String description = parts[3];
            String location = parts[4];
            String eventDate = parts[5];
            String startHours = parts[6];
            String startMinutes = parts[7];
            String endHours = parts[8];
            String endMinutes = parts[9];
            int maxParticipants = Integer.parseInt(parts[10]);

            // Собираем время в правильный формат
            String startTime = startHours + ":" + startMinutes;
            String endTime = endHours + ":" + endMinutes;
            String startTimeWithSeconds = startTime + ":00";
            String endTimeWithSeconds = endTime + ":00";

            String sql = "INSERT INTO events (name, type, description, location, event_date, start_time, end_time, max_participants) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stmt = db.getConnection().prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, type);
            stmt.setString(3, description);
            stmt.setString(4, location);
            stmt.setDate(5, java.sql.Date.valueOf(eventDate));
            stmt.setTime(6, java.sql.Time.valueOf(startTimeWithSeconds));
            stmt.setTime(7, java.sql.Time.valueOf(endTimeWithSeconds));
            stmt.setInt(8, maxParticipants);
            stmt.executeUpdate();

            return "OK: Мероприятие добавлено";

        } catch (NumberFormatException e) {
            return "ERROR: Неверный формат числа";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        } catch (IllegalArgumentException e) {
            return "ERROR: Неверный формат времени";
        }
    }

    private String getAllEvents() {
        StringBuilder result = new StringBuilder("EVENTS:");
        String sql = "SELECT id, name, type, description, location, event_date, start_time, end_time, max_participants FROM events ORDER BY event_date DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("name")).append(";")
                        .append(rs.getString("type")).append(";")
                        .append(rs.getString("description")).append(";")
                        .append(rs.getString("location")).append(";")
                        .append(rs.getDate("event_date")).append(";")
                        .append(rs.getTime("start_time")).append(";")
                        .append(rs.getTime("end_time")).append(";")
                        .append(rs.getInt("max_participants")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getActiveEvents() {
        StringBuilder result = new StringBuilder("EVENTS:");
        String sql = "SELECT id, name, type, description, location, event_date, start_time, end_time, max_participants FROM events WHERE event_date >= CURDATE() ORDER BY event_date ASC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("name")).append(";")
                        .append(rs.getString("type")).append(";")
                        .append(rs.getString("description")).append(";")
                        .append(rs.getString("location")).append(";")
                        .append(rs.getDate("event_date")).append(";")
                        .append(rs.getTime("start_time")).append(";")
                        .append(rs.getTime("end_time")).append(";")
                        .append(rs.getInt("max_participants")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String requestEvent(int eventId, int childId) {
        String checkEventSql = "SELECT id FROM events WHERE id = ?";
        try (PreparedStatement checkStmt = db.getConnection().prepareStatement(checkEventSql)) {
            checkStmt.setInt(1, eventId);
            ResultSet rs = checkStmt.executeQuery();
            if (!rs.next()) {
                return "ERROR: Мероприятие с ID " + eventId + " не найдено";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        String checkSql = "SELECT id FROM event_requests WHERE event_id = ? AND child_id = ?";
        try (PreparedStatement checkStmt = db.getConnection().prepareStatement(checkSql)) {
            checkStmt.setInt(1, eventId);
            checkStmt.setInt(2, childId);
            ResultSet rs = checkStmt.executeQuery();
            if (rs.next()) {
                return "ERROR: Вы уже подали заявку на это мероприятие";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        String sql = "INSERT INTO event_requests (event_id, child_id, status) VALUES (?, ?, 'pending')";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, eventId);
            stmt.setInt(2, childId);
            stmt.executeUpdate();
            return "OK: Заявка подана";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getEventRequests() {
        StringBuilder result = new StringBuilder("REQUESTS:");
        String sql = "SELECT er.id, e.name, c.full_name as child_name, er.request_date, er.status " +
                "FROM event_requests er " +
                "JOIN events e ON er.event_id = e.id " +
                "JOIN children c ON er.child_id = c.id " +
                "ORDER BY er.request_date DESC";
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("name")).append(";")
                        .append(rs.getString("child_name")).append(";")
                        .append(rs.getTimestamp("request_date")).append(";")
                        .append(rs.getString("status")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String updateRequestStatus(int requestId, String status) {
        String checkSql = "SELECT id FROM event_requests WHERE id = ?";
        try (PreparedStatement checkStmt = db.getConnection().prepareStatement(checkSql)) {
            checkStmt.setInt(1, requestId);
            ResultSet rs = checkStmt.executeQuery();
            if (!rs.next()) {
                return "ERROR: Заявка с ID " + requestId + " не найдена";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }

        String sql = "UPDATE event_requests SET status = ? WHERE id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setString(1, status);
            stmt.setInt(2, requestId);
            stmt.executeUpdate();
            return "OK: Статус заявки обновлён на " + status;
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getChildRequests(int childId) {
        StringBuilder result = new StringBuilder("REQUESTS:");
        String sql = "SELECT er.id, e.name, e.event_date, er.request_date, er.status " +
                "FROM event_requests er " +
                "JOIN events e ON er.event_id = e.id " +
                "WHERE er.child_id = ? " +
                "ORDER BY er.request_date DESC";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, childId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.append(rs.getInt("id")).append(";")
                        .append(rs.getString("name")).append(";")
                        .append(rs.getDate("event_date")).append(";")
                        .append(rs.getTimestamp("request_date")).append(";")
                        .append(rs.getString("status")).append("|");
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getScheduleByGroup(int groupId, int userId) {
        StringBuilder result = new StringBuilder("SCHEDULE:");
        String sql = "SELECT a.name, s.start_time, t.full_name, s.is_new, s.day_of_week, s.room_id " +
                "FROM schedule s " +
                "JOIN activities a ON s.activity_id = a.id " +
                "JOIN teachers t ON s.teacher_id = t.id " +
                "WHERE s.group_id = ? AND s.status = 'PUBLISHED' " +
                "ORDER BY s.day_of_week, s.start_time";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, groupId);
            ResultSet rs = stmt.executeQuery();
            boolean hasNew = false;
            while (rs.next()) {
                boolean isNew = rs.getBoolean("is_new");
                if (isNew) hasNew = true;
                result.append(rs.getString("name")).append(";")
                        .append(rs.getTime("start_time")).append(";")
                        .append(rs.getString("full_name")).append(";")
                        .append(isNew ? "true" : "false").append(";")
                        .append(rs.getInt("day_of_week")).append(";")
                        .append(rs.getInt("room_id")).append("|");
            }

            boolean hasViewed = checkIfUserViewedSchedule(userId, groupId);

            if (hasNew && !hasViewed) {
                return "SCHEDULE_NEW:" + result.substring(9);
            }
            return result.toString();
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private boolean checkIfUserViewedSchedule(int userId, int groupId) {
        if (userId == -1) return true;  // если не авторизован — считаем что видел

        String sql = "SELECT id FROM schedule_views WHERE user_id = ? AND group_id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, groupId);
            ResultSet rs = stmt.executeQuery();
            return rs.next();  // true — уже видел
        } catch (SQLException e) {
            return true;
        }
    }

    private String markScheduleViewed(int userId, int groupId) {
        String sql = "INSERT INTO schedule_views (user_id, group_id) VALUES (?, ?) ON DUPLICATE KEY UPDATE viewed_at = NOW()";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            stmt.setInt(2, groupId);
            stmt.executeUpdate();
            return "OK";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getScheduleByChild(int childId, int userId) {
        String groupSql = "SELECT group_id FROM children WHERE id = ?";
        try (PreparedStatement groupStmt = db.getConnection().prepareStatement(groupSql)) {
            groupStmt.setInt(1, childId);
            ResultSet groupRs = groupStmt.executeQuery();
            if (groupRs.next()) {
                int groupId = groupRs.getInt("group_id");
                return getScheduleByGroup(groupId, userId);
            }
            return "ERROR: Ребёнок не найден";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    private String getTeacherGroup(int userId) {
        String sql = "SELECT kg.id FROM kindergarten_groups kg " +
                "JOIN teachers t ON kg.teacher_id = t.id " +
                "WHERE t.user_id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "GROUP:" + rs.getInt("id");
            }
            return "ERROR: Группа не найдена";
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

    private String getParentChild(int userId) {
        String sql = "SELECT id FROM children WHERE user_id = ?";
        try (PreparedStatement stmt = db.getConnection().prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return "CHILD:" + rs.getInt("id");
            }
            return "ERROR: Ребёнок не найден";
        } catch (SQLException e) {
            e.printStackTrace();
            return "ERROR: " + e.getMessage();
        }
    }

}