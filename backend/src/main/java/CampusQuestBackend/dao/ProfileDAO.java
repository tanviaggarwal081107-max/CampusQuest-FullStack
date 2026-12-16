package CampusQuestBackend.dao;

import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.Student;
import CampusQuestBackend.model.Teacher;
import CampusQuestBackend.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class ProfileDAO {
    public User findByUserId(int userId) throws SQLException {
        String query = "SELECT u.full_name, u.email, u.role, u.approval_status, "
                + "p.department, p.year_of_study, p.semester, p.designation, "
                + "p.skills "
                + "FROM users u LEFT JOIN user_profiles p ON u.id = p.user_id "
                + "WHERE u.id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userId);

            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }

                User user = new User(
                        userId,
                        results.getString("full_name"),
                        results.getString("email"),
                        null,
                        results.getString("role"),
                        results.getString("approval_status"));
                user.setDepartment(results.getString("department"));
                user.setYearOfStudy((Integer) results.getObject("year_of_study"));
                user.setSemester((Integer) results.getObject("semester"));
                user.setDesignation(results.getString("designation"));
                user.setSkills(results.getString("skills"));
                return user;
            }
        }
    }

    public void saveProfile(Connection connection, int userId,
            Student student, Teacher teacher) throws SQLException {
        String query = "INSERT INTO user_profiles "
                + "(user_id, department, year_of_study, skills, semester, designation) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, userId);

            if (student != null) {
                statement.setString(2, student.getDepartment());
                statement.setInt(3, student.getYearOfStudy());
                statement.setString(4, student.getSkills());
                statement.setInt(5, student.getSemester());
                statement.setNull(6, Types.VARCHAR);
            } else {
                statement.setString(2, teacher.getDepartment());
                statement.setNull(3, Types.INTEGER);
                statement.setNull(4, Types.VARCHAR);
                statement.setNull(5, Types.INTEGER);
                statement.setString(6, teacher.getDesignation());
            }

            statement.executeUpdate();
        }
    }
}
