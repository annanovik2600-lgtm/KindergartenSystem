package server;

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class ServerApp {
    private static final int PORT = 8080;
    private static final int MAX_CLIENTS = 10;

    public static void main(String[] args) {
        DatabaseConnection db = new DatabaseConnection();
        if (!db.connect()) {
            System.err.println("Не удалось подключиться к БД. Сервер остановлен.");
            return;
        }
        ExecutorService executorService = Executors.newFixedThreadPool(MAX_CLIENTS);

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            System.out.println("Сервер ДОУ запущен на порту " + PORT);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                System.out.println("Клиент подключился: " + clientSocket.getInetAddress());
                executorService.submit(new ClientHandler(clientSocket, db));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            executorService.shutdown();
            db.disconnect();
        }
    }
}