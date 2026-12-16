package CampusQuestBackend.service;

import CampusQuestBackend.dao.ProfileDAO;
import CampusQuestBackend.model.User;
import java.sql.SQLException;

public class ProfileService {
    private final ProfileDAO profileDAO = new ProfileDAO();

    public User getProfile(int userId) throws SQLException {
        return profileDAO.findByUserId(userId);
    }
}
