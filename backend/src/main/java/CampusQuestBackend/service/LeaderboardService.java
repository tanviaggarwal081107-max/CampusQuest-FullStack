package CampusQuestBackend.service;

import CampusQuestBackend.dao.LeaderboardDAO;
import CampusQuestBackend.model.LeaderboardEntry;
import java.sql.SQLException;
import java.util.List;

public class LeaderboardService {
    private final LeaderboardDAO leaderboardDAO = new LeaderboardDAO();

    public List<LeaderboardEntry> getLeaderboard() throws SQLException {
        return leaderboardDAO.getLeaderboard();
    }
}
