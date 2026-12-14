package server;

import java.sql.*;

public class DatabaseConnection {
    private Connection connection;

    private static final String URL = "jdbc:mysql://localhost:3306/kindergarten_db";
    private static final String USER = "root";
    private static final String PASSWORD = "24102006";

    public boolean connect() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Успешное подключение к БД!");
            return true;
        } catch (ClassNotFoundException e) {
            System.err.println("Драйвер MySQL не найден! Добавьте JAR-файл в проект.");
            e.printStackTrace();
            return false;
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean connect(String customUser, String customPassword) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            connection = DriverManager.getConnection(URL, customUser, customPassword);
            System.out.println("Успешное подключение к БД с пользователем: " + customUser);
            return true;
        } catch (ClassNotFoundException e) {
            System.err.println("Драйвер MySQL не найден!");
            e.printStackTrace();
            return false;
        } catch (SQLException e) {
            System.err.println("Ошибка подключения к БД: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public Connection getConnection() {
        return connection;
    }

    public void disconnect() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Соединение с БД закрыто");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void testOverload() {
        connect("test", "test");
    }
}