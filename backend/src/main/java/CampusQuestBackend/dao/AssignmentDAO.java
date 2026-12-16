package CampusQuestBackend.dao;

import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.Assignment;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AssignmentDAO {
    public List<Assignment> getAssignments(int userId, boolean teacherView)
            throws SQLException {
        String query = "SELECT a.id, a.title, a.description, "
                + "s.subject_name, a.due_date "
                + "FROM assignments a "
                + "LEFT JOIN subjects s ON a.subject_id = s.id ";
        if (teacherView) {
            query += "WHERE a.teacher_id = ? ";
        }
        query += "ORDER BY a.due_date";

        List<Assignment> assignments = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (teacherView) {
                statement.setInt(1, userId);
            }

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    assignments.add(new Assignment(
                            results.getInt("id"),
                            results.getString("title"),
                            results.getString("subject_name"),
                            results.getString("description"),
                            results.getString("due_date")));
                }
            }
        }
        return assignments;
    }
}
