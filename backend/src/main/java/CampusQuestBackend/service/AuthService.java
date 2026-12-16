package CampusQuestBackend.service;

import CampusQuestBackend.dao.AcademicDAO;
import CampusQuestBackend.dao.ProfileDAO;
import CampusQuestBackend.dao.UserDAO;
import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.Student;
import CampusQuestBackend.model.Teacher;
import CampusQuestBackend.model.User;
import CampusQuestBackend.util.PasswordUtil;
import java.security.GeneralSecurityException;
import java.sql.Connection;
import java.sql.SQLException;

public class AuthService {
    public enum LoginStatus {
        SUCCESS,
        USER_NOT_FOUND,
        INCORRECT_PASSWORD,
        PENDING_APPROVAL,
        ROLE_MISMATCH
    }

    public enum RegistrationStatus {
        VALID_CREDENTIALS,
        REGISTERED,
        INVALID_ROLE,
        EMPTY_FIELDS,
        PASSWORD_MISMATCH,
        PASSWORD_TOO_SHORT,
        INVALID_PROFILE,
        EMAIL_EXISTS
    }

    public static class LoginResult {
        private final LoginStatus status;
        private final User user;

        private LoginResult(LoginStatus status, User user) {
            this.status = status;
            this.user = user;
        }

        public LoginStatus getStatus() {
            return status;
        }

        public User getUser() {
            return user;
        }
    }

    private final UserDAO userDAO = new UserDAO();
    private final ProfileDAO profileDAO = new ProfileDAO();
    private final AcademicDAO academicDAO = new AcademicDAO();

    public boolean isSupportedRole(String role) {
        return "STUDENT".equals(role) || "TEACHER".equals(role);
    }

    public boolean isValidStudentDetails(
            String department, int yearOfStudy, int semester) {
        return !isBlank(department)
                && yearOfStudy >= 1
                && yearOfStudy <= 4
                && semester >= 1
                && semester <= 8;
    }

    public boolean isValidTeacherDetails(String department, String designation) {
        return !isBlank(department) && !isBlank(designation);
    }

    public RegistrationStatus validateCredentials(String name, String email,
            String password, String confirmPassword, String role) {
        if (!isSupportedRole(role)) {
            return RegistrationStatus.INVALID_ROLE;
        }
        if (isBlank(name) || isBlank(email) || password == null || password.isEmpty()) {
            return RegistrationStatus.EMPTY_FIELDS;
        }
        if (!password.equals(confirmPassword)) {
            return RegistrationStatus.PASSWORD_MISMATCH;
        }
        if (password.length() < 8) {
            return RegistrationStatus.PASSWORD_TOO_SHORT;
        }
        return RegistrationStatus.VALID_CREDENTIALS;
    }

    public LoginResult login(String email, String password, String selectedRole)
            throws SQLException, GeneralSecurityException {
        User user = userDAO.findByEmail(email);
        if (user == null) {
            return new LoginResult(LoginStatus.USER_NOT_FOUND, null);
        }
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            return new LoginResult(LoginStatus.INCORRECT_PASSWORD, null);
        }
        if (!"APPROVED".equals(user.getApprovalStatus())) {
            return new LoginResult(LoginStatus.PENDING_APPROVAL, null);
        }
        if (selectedRole == null || !selectedRole.equals(user.getRole())) {
            return new LoginResult(LoginStatus.ROLE_MISMATCH, null);
        }
        return new LoginResult(LoginStatus.SUCCESS, user);
    }

    public RegistrationStatus register(String name, String email,
            String password, String confirmPassword, String role,
            Student student, Teacher teacher)
            throws SQLException, GeneralSecurityException {
        RegistrationStatus validation =
                validateCredentials(name, email, password, confirmPassword, role);
        if (validation != RegistrationStatus.VALID_CREDENTIALS) {
            return validation;
        }
        if (!validProfile(role, student, teacher)) {
            return RegistrationStatus.INVALID_PROFILE;
        }

        String status = "STUDENT".equals(role) ? "APPROVED" : "PENDING";
        User user = new User(
                name, email, PasswordUtil.hashPassword(password), role, status);

        try (Connection connection = DBConnection.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                if (userDAO.emailExists(connection, email)) {
                    connection.rollback();
                    return RegistrationStatus.EMAIL_EXISTS;
                }

                int userId = userDAO.insertUser(connection, user);
                profileDAO.saveProfile(connection, userId, student, teacher);
                if (teacher != null) {
                    academicDAO.assignSubjects(
                            connection, userId, teacher.getSubjectIds());
                }
                connection.commit();
                return RegistrationStatus.REGISTERED;
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        }
    }

    private boolean validProfile(String role, Student student, Teacher teacher) {
        if ("STUDENT".equals(role)) {
            return student != null && isValidStudentDetails(
                    student.getDepartment(),
                    student.getYearOfStudy(),
                    student.getSemester())
                    && teacher == null;
        }
        return teacher != null
                && isValidTeacherDetails(
                        teacher.getDepartment(), teacher.getDesignation())
                && !teacher.getSubjectIds().isEmpty()
                && student == null;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
