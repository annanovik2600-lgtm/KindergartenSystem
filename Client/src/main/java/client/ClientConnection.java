package client;

import java.io.*;
import java.net.*;

public class ClientConnection {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public void connect(String host, int port) throws IOException {
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
        System.out.println("Подключено к серверу " + host + ":" + port);
    }

    public String sendCommand(String command) throws IOException, ClassNotFoundException {
        System.out.println("Отправка команды: " + command);
        out.writeObject(command);
        out.flush();
        String response = (String) in.readObject();
        System.out.println("Получен ответ: " + response);
        return response;
    }

    public void close() throws IOException {
        if (socket != null) socket.close();
    }
}