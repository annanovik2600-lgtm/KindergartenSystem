package observer;

public class TeacherObserver implements Observer {
    private int groupId;
    private java.sql.Connection connection;

    public TeacherObserver(int groupId, java.sql.Connection connection) {
        this.groupId = groupId;
        this.connection = connection;
    }

    @Override
    public void update(int publishedGroupId) {
        if (publishedGroupId == groupId) {
            String sql = "DELETE FROM schedule_views WHERE user_id = (SELECT user_id FROM teachers WHERE id = (SELECT teacher_id FROM kindergarten_groups WHERE id = ?)) AND group_id = ?";
            try (java.sql.PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, groupId);
                stmt.setInt(2, groupId);
                stmt.executeUpdate();
                System.out.println("Воспитатель группы " + groupId + " уведомлён о новом расписании");
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
        }
    }
}