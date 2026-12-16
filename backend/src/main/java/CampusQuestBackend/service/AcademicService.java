package CampusQuestBackend.service;

import CampusQuestBackend.dao.AcademicDAO;
import CampusQuestBackend.model.AttendanceSummary;
import CampusQuestBackend.model.Subject;
import CampusQuestBackend.model.TimetableEntry;
import java.sql.SQLException;
import java.util.List;

public class AcademicService {
    private final AcademicDAO academicDAO = new AcademicDAO();

    public List<Subject> getAvailableSubjects() throws SQLException {
        return academicDAO.getAvailableSubjects();
    }

    public List<Subject> getSubjects() throws SQLException {
        return academicDAO.getSubjects();
    }

    public List<Subject> getTeacherSubjects(int teacherId) throws SQLException {
        return academicDAO.getTeacherSubjects(teacherId);
    }

    public List<TimetableEntry> getTimetable(int userId, boolean teacherView)
            throws SQLException {
        return academicDAO.getTimetable(userId, teacherView);
    }

    public List<AttendanceSummary> getAttendance(int studentId)
            throws SQLException {
        return academicDAO.getAttendance(studentId);
    }
}
