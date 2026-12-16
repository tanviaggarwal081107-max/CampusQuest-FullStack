package CampusQuestBackend.service;

import CampusQuestBackend.dao.AssignmentDAO;
import CampusQuestBackend.model.Assignment;
import java.sql.SQLException;
import java.util.List;

public class AssignmentService {
    private final AssignmentDAO assignmentDAO = new AssignmentDAO();

    public List<Assignment> getAssignments(int userId, boolean teacherView)
            throws SQLException {
        return assignmentDAO.getAssignments(userId, teacherView);
    }
}
