package observer;

public class ParentObserver implements Observer {
    private int childGroupId;
    private java.sql.Connection connection;

    public ParentObserver(int childGroupId, java.sql.Connection connection) {
        this.childGroupId = childGroupId;
        this.connection = connection;
    }

    @Override
    public void update(int groupId) {
        if (groupId == childGroupId) {
            String sql = "DELETE FROM schedule_views WHERE user_id = (SELECT user_id FROM children WHERE group_id = ? LIMIT 1) AND group_id = ?";
            try (java.sql.PreparedStatement stmt = connection.prepareStatement(sql)) {
                stmt.setInt(1, groupId);
                stmt.setInt(2, groupId);
                stmt.executeUpdate();
                System.out.println("Родитель группы " + childGroupId + " уведомлён о новом расписании");
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
        }
    }
}