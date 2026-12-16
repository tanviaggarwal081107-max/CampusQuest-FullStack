package CampusQuestBackend.dao;

import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.LeaderboardEntry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class LeaderboardDAO {
    public List<LeaderboardEntry> getLeaderboard() throws SQLException {
        String query = "SELECT u.full_name, l.student_id, "
                + "l.total_xp, l.total_karma "
                + "FROM leaderboard l JOIN users u ON l.student_id = u.id "
                + "ORDER BY l.total_xp DESC, l.total_karma DESC";
        List<LeaderboardEntry> leaderboard = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                leaderboard.add(new LeaderboardEntry(
                        results.getInt("student_id"),
                        results.getString("full_name"),
                        results.getInt("total_xp"),
                        results.getInt("total_karma")));
            }
        }
        return leaderboard;
    }
}
