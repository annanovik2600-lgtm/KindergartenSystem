package views;
import models.Utils;
import client.ClientConnection;
import javax.swing.*;
import java.awt.*;

public class AbsencesPanel extends JPanel {
    private ClientConnection connection;
    private int childId;

    public AbsencesPanel(ClientConnection connection, int childId) {
        this.connection = connection;
        this.childId = childId;

        setLayout(new BorderLayout());
        setBackground(new Color(45, 55, 80));

        JTextArea absencesArea = new JTextArea();
        absencesArea.setEditable(false);
        absencesArea.setBackground(new Color(35, 45, 70));
        absencesArea.setForeground(Color.WHITE);
        absencesArea.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        loadAbsences(absencesArea);

        add(new JScrollPane(absencesArea), BorderLayout.CENTER);
    }

    private void loadAbsences(JTextArea area) {
        try {
            String response = connection.sendCommand("GET_CHILD_ABSENCES:" + childId);
            if (response.startsWith("ABSENCES:")) {
                String data = response.substring(9);
                if (data.isEmpty()) {
                    area.setText("Пропусков нет. Ребёнок посещал все занятия.");
                } else {
                    StringBuilder sb = new StringBuilder();
                    sb.append("Пропуски занятий:\n\n");
                    for (String entry : data.split("\\|")) {
                        if (!entry.isEmpty()) {
                            String[] parts = entry.split(";");
                            if (parts.length == 2) {
                                String date = parts[0];
                                String status = parts[1];
                                String statusText = Utils.getStatusText(status);
                                sb.append("• ").append(date).append(" — ").append(statusText).append("\n");
                            }
                        }
                    }
                    area.setText(sb.toString());
                }
            } else {
                area.setText("Ошибка загрузки: " + response);
            }
        } catch (Exception ex) {
            area.setText("Ошибка соединения: " + ex.getMessage());
        }
    }
}