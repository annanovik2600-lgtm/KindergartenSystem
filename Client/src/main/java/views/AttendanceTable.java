package views;

import client.ClientConnection;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.JFXPanel;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javax.swing.*;

public class AttendanceTable {

    public static void showReport(ClientConnection connection, int groupId) {
        JFrame frame = new JFrame("Отчёт о посещаемости группы " + groupId);
        frame.setSize(750, 500);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null);

        JFXPanel fxPanel = new JFXPanel();
        frame.add(fxPanel);

        Platform.runLater(() -> {
            TableView<ChildAttendance> table = createTable(connection, groupId);
            VBox vbox = new VBox(table);
            Scene scene = new Scene(vbox, 730, 450);
            fxPanel.setScene(scene);
        });

        frame.setVisible(true);
    }

    private static TableView<ChildAttendance> createTable(ClientConnection connection, int groupId) {
        TableView<ChildAttendance> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<ChildAttendance, String> nameCol = new TableColumn<>("ФИО ребёнка");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<ChildAttendance, Integer> presentCol = new TableColumn<>("Присутствий");
        presentCol.setCellValueFactory(new PropertyValueFactory<>("present"));

        TableColumn<ChildAttendance, Integer> absentCol = new TableColumn<>("Отсутствий");
        absentCol.setCellValueFactory(new PropertyValueFactory<>("absent"));

        TableColumn<ChildAttendance, Integer> sickCol = new TableColumn<>("Болел");
        sickCol.setCellValueFactory(new PropertyValueFactory<>("sick"));

        TableColumn<ChildAttendance, Integer> requestCol = new TableColumn<>("Заявление");
        requestCol.setCellValueFactory(new PropertyValueFactory<>("parentRequest"));

        TableColumn<ChildAttendance, Double> percentCol = new TableColumn<>("Посещаемость %");
        percentCol.setCellValueFactory(new PropertyValueFactory<>("percent"));

        table.getColumns().addAll(nameCol, presentCol, absentCol, sickCol, requestCol, percentCol);
        table.setItems(loadData(connection, groupId));

        return table;
    }

    private static ObservableList<ChildAttendance> loadData(ClientConnection connection, int groupId) {
        ObservableList<ChildAttendance> data = FXCollections.observableArrayList();

        try {
            String response = connection.sendCommand("GET_ATTENDANCE_REPORT:" + groupId);

            if (response.startsWith("REPORT:")) {
                String content = response.substring(7);
                if (content.isEmpty()) {
                    data.add(new ChildAttendance("Нет данных", 0, 0, 0, 0, 0));
                    return data;
                }

                for (String child : content.split("\\|")) {
                    if (!child.isEmpty()) {
                        String[] parts = child.split(";");
                        if (parts.length >= 7) {
                            String name = parts[1];
                            int present = Integer.parseInt(parts[2]);
                            int absent = Integer.parseInt(parts[3]);
                            int sick = Integer.parseInt(parts[4]);
                            int request = Integer.parseInt(parts[5]);
                            String percentStr = parts[6].replace(',', '.');
                            double percent = Double.parseDouble(percentStr);
                            data.add(new ChildAttendance(name, present, absent, sick, request, percent));
                        }
                    }
                }
            } else {
                data.add(new ChildAttendance("Ошибка загрузки", 0, 0, 0, 0, 0));
            }
        } catch (Exception e) {
            e.printStackTrace();
            data.add(new ChildAttendance("Ошибка: " + e.getMessage(), 0, 0, 0, 0, 0));
        }
        return data;
    }

    public static class ChildAttendance {
        private final String name;
        private final int present;
        private final int absent;
        private final int sick;
        private final int parentRequest;
        private final double percent;

        public ChildAttendance(String name, int present, int absent, int sick, int parentRequest, double percent) {
            this.name = name;
            this.present = present;
            this.absent = absent;
            this.sick = sick;
            this.parentRequest = parentRequest;
            this.percent = percent;
        }

        public String getName() { return name; }
        public int getPresent() { return present; }
        public int getAbsent() { return absent; }
        public int getSick() { return sick; }
        public int getParentRequest() { return parentRequest; }
        public double getPercent() { return percent; }
    }
}