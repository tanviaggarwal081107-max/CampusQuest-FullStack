package CampusQuestBackend.menu;

import CampusQuestBackend.model.Assignment;
import CampusQuestBackend.model.Subject;
import CampusQuestBackend.model.TimetableEntry;
import CampusQuestBackend.model.User;
import CampusQuestBackend.service.AcademicService;
import CampusQuestBackend.service.AssignmentService;
import CampusQuestBackend.service.ProfileService;
import CampusQuestBackend.util.ConsoleInput;
import java.sql.SQLException;
import java.util.List;

public class TeacherDashboard {
    private final ConsoleInput input;
    private final ProfileService profileService = new ProfileService();
    private final AcademicService academicService = new AcademicService();
    private final AssignmentService assignmentService = new AssignmentService();

    public TeacherDashboard(ConsoleInput input) {
        this.input = input;
    }

    public void run(User user) throws SQLException {
        while (true) {
            System.out.println("\n================================");
            System.out.println("       TEACHER DASHBOARD");
            System.out.println("================================");
            System.out.println("Welcome, " + user.getFullName());
            System.out.println("--------------------------------");
            System.out.println("1. My Profile");
            System.out.println("2. My Subjects");
            System.out.println("3. My Timetable");
            System.out.println("4. My Assignments");
            System.out.println("5. Logout");

            int choice;
            try {
                choice = input.readInt("Enter your choice: ");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

            switch (choice) {
                case 1:
                    showProfile(user.getId());
                    break;
                case 2:
                    showSubjects(user.getId());
                    break;
                case 3:
                    showTimetable(user.getId());
                    break;
                case 4:
                    showAssignments(user.getId());
                    break;
                case 5:
                    System.out.println("Logging out...");
                    return;
                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    private void showProfile(int userId) throws SQLException {
        User user = profileService.getProfile(userId);
        if (user == null) {
            return;
        }

        System.out.println("\n========== MY PROFILE ==========");
        System.out.println("Name: " + user.getFullName());
        System.out.println("Email: " + user.getEmail());
        System.out.println("Role: " + user.getRole());
        System.out.println("Account Status: " + user.getApprovalStatus());
        System.out.println("Department / Branch: " + user.getDepartment());
        System.out.println("Year: " + user.getYearOfStudy());
        System.out.println("Semester: " + user.getSemester());
        System.out.println("Designation: " + user.getDesignation());
        System.out.println("Skills: " + user.getSkills());
    }

    private void showSubjects(int teacherId) throws SQLException {
        System.out.println("\n========== MY SUBJECTS ==========");
        List<Subject> subjects = academicService.getTeacherSubjects(teacherId);
        if (subjects.isEmpty()) {
            System.out.println("No subjects assigned yet.");
            return;
        }
        for (Subject subject : subjects) {
            System.out.println(subject.getName()
                    + " | " + subject.getCode()
                    + " | Semester: " + subject.getSemester());
        }
    }

    private void showTimetable(int teacherId) throws SQLException {
        System.out.println("\n========== TIMETABLE ==========");
        List<TimetableEntry> timetable =
                academicService.getTimetable(teacherId, true);
        if (timetable.isEmpty()) {
            System.out.println("No timetable records found.");
            return;
        }
        for (TimetableEntry entry : timetable) {
            System.out.println("\nDay: " + entry.getDay()
                    + "\nSubject: " + entry.getSubjectName()
                    + "\nTeacher: " + entry.getTeacherName()
                    + "\nTime: " + entry.getStartTime()
                    + " - " + entry.getEndTime()
                    + "\nRoom: " + entry.getRoom());
        }
    }

    private void showAssignments(int teacherId) throws SQLException {
        System.out.println("\n========== ASSIGNMENTS ==========");
        List<Assignment> assignments =
                assignmentService.getAssignments(teacherId, true);
        if (assignments.isEmpty()) {
            System.out.println("No assignments found.");
            return;
        }
        for (Assignment assignment : assignments) {
            String subject = assignment.getSubjectName() == null
                    ? "Subject not found" : assignment.getSubjectName();
            System.out.println("\nAssignment ID: " + assignment.getId()
                    + "\nTitle: " + assignment.getTitle()
                    + "\nSubject: " + subject
                    + "\nDescription: " + assignment.getDescription()
                    + "\nDue Date: " + assignment.getDueDate());
        }
    }
}
