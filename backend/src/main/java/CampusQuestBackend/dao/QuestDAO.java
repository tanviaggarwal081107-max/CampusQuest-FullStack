package CampusQuestBackend.dao;

import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.Quest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class QuestDAO {
    public List<Quest> getQuests(int studentId) throws SQLException {
        String query = "SELECT q.id, q.title, q.description, q.category, "
                + "q.xp_reward, q.karma_reward, "
                + "COALESCE(sq.status, 'Not Started') AS quest_status "
                + "FROM quests q LEFT JOIN student_quests sq "
                + "ON q.id = sq.quest_id AND sq.student_id = ? ORDER BY q.id";
        List<Quest> quests = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, studentId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    quests.add(new Quest(
                            results.getInt("id"),
                            results.getString("title"),
                            results.getString("description"),
                            results.getString("category"),
                            results.getInt("xp_reward"),
                            results.getInt("karma_reward"),
                            results.getString("quest_status")));
                }
            }
        }
        return quests;
    }

    public String getQuestTitle(int questId) throws SQLException {
        String query = "SELECT title FROM quests WHERE id = ?";
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, questId);

            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? results.getString("title") : null;
            }
        }
    }

    public boolean updateStatus(int studentId, int questId, String newStatus)
            throws SQLException {
        try (Connection connection = DBConnection.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);

            try {
                String currentStatus = getCurrentStatus(connection, studentId, questId);
                if ("Completed".equals(currentStatus)) {
                    connection.rollback();
                    return false;
                }

                if (currentStatus == null) {
                    insertPendingQuest(connection, studentId, questId);
                }

                updateQuest(connection, studentId, questId, newStatus);
                connection.commit();
                return true;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    private String getCurrentStatus(Connection connection, int studentId, int questId)
            throws SQLException {
        String query = "SELECT status FROM student_quests "
                + "WHERE student_id = ? AND quest_id = ? FOR UPDATE";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, studentId);
            statement.setInt(2, questId);

            try (ResultSet results = statement.executeQuery()) {
                return results.next() ? results.getString("status") : null;
            }
        }
    }

    private void insertPendingQuest(Connection connection, int studentId, int questId)
            throws SQLException {
        String query = "INSERT INTO student_quests "
                + "(student_id, quest_id, status) VALUES (?, ?, 'Pending')";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, studentId);
            statement.setInt(2, questId);
            statement.executeUpdate();
        }
    }

    private void updateQuest(Connection connection, int studentId,
            int questId, String newStatus) throws SQLException {
        String query = "UPDATE student_quests SET status = ?, "
                + "completed_at = CASE WHEN ? = 'Completed' "
                + "THEN CURRENT_TIMESTAMP ELSE NULL END "
                + "WHERE student_id = ? AND quest_id = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, newStatus);
            statement.setString(2, newStatus);
            statement.setInt(3, studentId);
            statement.setInt(4, questId);
            statement.executeUpdate();
        }
    }
}
