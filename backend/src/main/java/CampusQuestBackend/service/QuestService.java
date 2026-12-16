package CampusQuestBackend.service;

import CampusQuestBackend.dao.QuestDAO;
import CampusQuestBackend.model.Quest;
import java.sql.SQLException;
import java.util.List;

public class QuestService {
    public enum UpdateResult {
        UPDATED,
        ALREADY_COMPLETED,
        INVALID_STATUS
    }

    private final QuestDAO questDAO = new QuestDAO();

    public List<Quest> getQuests(int studentId) throws SQLException {
        return questDAO.getQuests(studentId);
    }

    public String getQuestTitle(int questId) throws SQLException {
        return questDAO.getQuestTitle(questId);
    }

    public UpdateResult updateStatus(int studentId, int questId, String newStatus)
            throws SQLException {
        if (!"In Progress".equals(newStatus) && !"Completed".equals(newStatus)) {
            return UpdateResult.INVALID_STATUS;
        }
        return questDAO.updateStatus(studentId, questId, newStatus)
                ? UpdateResult.UPDATED : UpdateResult.ALREADY_COMPLETED;
    }
}
