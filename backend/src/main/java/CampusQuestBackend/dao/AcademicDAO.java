package CampusQuestBackend.dao;

import CampusQuestBackend.db.DBConnection;
import CampusQuestBackend.model.AttendanceSummary;
import CampusQuestBackend.model.Subject;
import CampusQuestBackend.model.TimetableEntry;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AcademicDAO {
    public List<Subject> getAvailableSubjects() throws SQLException {
        String query = "SELECT id, subject_name, subject_code, semester FROM subjects";
        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                subjects.add(readSubject(results));
            }
        }
        return subjects;
    }

    public List<Subject> getSubjects() throws SQLException {
        String query = "SELECT id, subject_name, subject_code, semester "
                + "FROM subjects ORDER BY semester";
        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query);
             ResultSet results = statement.executeQuery()) {
            while (results.next()) {
                subjects.add(readSubject(results));
            }
        }
        return subjects;
    }

    public List<Subject> getTeacherSubjects(int teacherId) throws SQLException {
        String query = "SELECT s.id, s.subject_name, s.subject_code, s.semester "
                + "FROM teacher_subjects ts "
                + "JOIN subjects s ON ts.subject_id = s.id "
                + "WHERE ts.teacher_id = ?";
        List<Subject> subjects = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, teacherId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    subjects.add(readSubject(results));
                }
            }
        }
        return subjects;
    }

    public List<TimetableEntry> getTimetable(int userId, boolean teacherView)
            throws SQLException {
        String query = "SELECT s.subject_name, u.full_name, t.day_of_week, "
                + "t.start_time, t.end_time, t.room "
                + "FROM timetable t "
                + "JOIN subjects s ON t.subject_id = s.id "
                + "LEFT JOIN users u ON t.teacher_id = u.id ";
        if (teacherView) {
            query += "WHERE t.teacher_id = ? ";
        }
        query += "ORDER BY FIELD(t.day_of_week, "
                + "'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday')";

        List<TimetableEntry> timetable = new ArrayList<>();
        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            if (teacherView) {
                statement.setInt(1, userId);
            }

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    timetable.add(new TimetableEntry(
                            results.getString("day_of_week"),
                            results.getString("subject_name"),
                            results.getString("full_name"),
                            results.getString("start_time"),
                            results.getString("end_time"),
                            results.getString("room")));
                }
            }
        }
        return timetable;
    }

    public List<AttendanceSummary> getAttendance(int studentId)
            throws SQLException {
        String query = "SELECT s.subject_name, COUNT(*) AS total, "
                + "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present, "
                + "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent, "
                + "ROUND(100.0 * SUM(CASE WHEN a.status = 'Present' "
                + "THEN 1 ELSE 0 END) / COUNT(*), 2) AS percentage "
                + "FROM attendance a "
                + "JOIN subjects s ON a.subject_id = s.id "
                + "WHERE a.student_id = ? "
                + "GROUP BY s.id, s.subject_name";
        List<AttendanceSummary> attendance = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(query)) {
            statement.setInt(1, studentId);

            try (ResultSet results = statement.executeQuery()) {
                while (results.next()) {
                    attendance.add(new AttendanceSummary(
                            results.getString("subject_name"),
                            results.getInt("total"),
                            results.getInt("present"),
                            results.getInt("absent"),
                            results.getDouble("percentage")));
                }
            }
        }
        return attendance;
    }

    public void assignSubjects(Connection connection, int teacherId,
            List<Integer> subjectIds) throws SQLException {
        String query = "INSERT INTO teacher_subjects (teacher_id, subject_id) "
                + "VALUES (?, ?)";

        try (PreparedStatement statement = connection.prepareStatement(query)) {
            for (int subjectId : subjectIds) {
                statement.setInt(1, teacherId);
                statement.setInt(2, subjectId);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    private Subject readSubject(ResultSet results) throws SQLException {
        return new Subject(
                results.getInt("id"),
                results.getString("subject_name"),
                results.getString("subject_code"),
                results.getInt("semester"));
    }
}
