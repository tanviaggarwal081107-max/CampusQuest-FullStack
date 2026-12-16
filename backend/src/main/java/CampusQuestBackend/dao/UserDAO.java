package CampusQuestBackend.dao;

import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class UserDAO {
    public User findByEmail(String email) throws SQLException {
        String query = "SELECT id, full_name, email, password, role, approval_status "
                + "FROM users WHERE email = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);

            try (ResultSet results = statement.executeQuery()) {
                if (!results.next()) {
                    return null;
                }
                return new User(
                        results.getInt("id"),
                        results.getString("full_name"),
                        results.getString("email"),
                        results.getString("password"),
                        results.getString("role"),
                        results.getString("approval_status"));
            }
        }
    }

    public boolean emailExists(Connection connection, String email)
            throws SQLException {
        String query = "SELECT id FROM users WHERE email = ?";
        try (PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setString(1, email);
            try (ResultSet results = statement.executeQuery()) {
                return results.next();
            }
        }
    }

    public int insertUser(Connection connection, User user) throws SQLException {
        String query = "INSERT INTO users "
                + "(full_name, email, password, role, approval_status) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(
                query, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, user.getFullName());
            statement.setString(2, user.getEmail());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());
            statement.setString(5, user.getApprovalStatus());
            statement.executeUpdate();

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                if (!generatedKeys.next()) {
                    throw new SQLException("Could not get registered user ID.");
                }
                return generatedKeys.getInt(1);
            }
        }
    }
}
