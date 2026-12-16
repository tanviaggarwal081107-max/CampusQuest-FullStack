package CampusQuestBackend.menu;

import CampusQuestBackend.model.Assignment;
import CampusQuestBackend.model.AttendanceSummary;
import CampusQuestBackend.model.LeaderboardEntry;
import CampusQuestBackend.model.Quest;
import CampusQuestBackend.model.Subject;
import CampusQuestBackend.model.TimetableEntry;
import CampusQuestBackend.model.User;
import CampusQuestBackend.service.AcademicService;
import CampusQuestBackend.service.AssignmentService;
import CampusQuestBackend.service.LeaderboardService;
import CampusQuestBackend.service.ProfileService;
import CampusQuestBackend.service.QuestService;
import CampusQuestBackend.util.ConsoleInput;
import java.sql.SQLException;
import java.util.List;

public class StudentDashboard {
    private final ConsoleInput input;
    private final ProfileService profileService = new ProfileService();
    private final AcademicService academicService = new AcademicService();
    private final AssignmentService assignmentService = new AssignmentService();
    private final QuestService questService = new QuestService();
    private final LeaderboardService leaderboardService = new LeaderboardService();

    public StudentDashboard(ConsoleInput input) {
        this.input = input;
    }

    public void run(User user) throws SQLException {
        while (true) {
            System.out.println("\n================================");
            System.out.println("       STUDENT DASHBOARD");
            System.out.println("================================");
            System.out.println("Welcome, " + user.getFullName());
            System.out.println("--------------------------------");
            System.out.println("1. My Profile");
            System.out.println("2. My Subjects");
            System.out.println("3. My Timetable");
            System.out.println("4. My Assignments");
            System.out.println("5. My Attendance");
            System.out.println("6. My Quests");
            System.out.println("7. My Leaderboard");
            System.out.println("8. Logout");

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
                    showSubjects();
                    break;
                case 3:
                    showTimetable(user.getId());
                    break;
                case 4:
                    showAssignments(user.getId());
                    break;
                case 5:
                    showAttendance(user.getId());
                    break;
                case 6:
                    showQuests(user.getId());
                    break;
                case 7:
                    showLeaderboard(user.getId());
                    break;
                case 8:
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

    private void showSubjects() throws SQLException {
        System.out.println("\n========== AVAILABLE SUBJECTS ==========");
        for (Subject subject : academicService.getSubjects()) {
            System.out.println(subject.getId() + ". " + subject.getName()
                    + " | Code: " + subject.getCode()
                    + " | Semester: " + subject.getSemester());
        }
    }

    private void showTimetable(int userId) throws SQLException {
        System.out.println("\n========== TIMETABLE ==========");
        List<TimetableEntry> timetable =
                academicService.getTimetable(userId, false);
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

    private void showAssignments(int userId) throws SQLException {
        System.out.println("\n========== ASSIGNMENTS ==========");
        List<Assignment> assignments =
                assignmentService.getAssignments(userId, false);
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

    private void showAttendance(int studentId) throws SQLException {
        System.out.println("\n========== MY ATTENDANCE ==========");
        List<AttendanceSummary> attendance =
                academicService.getAttendance(studentId);
        if (attendance.isEmpty()) {
            System.out.println("No attendance records found for your account.");
            return;
        }
        for (AttendanceSummary summary : attendance) {
            System.out.println("\nSubject: " + summary.getSubjectName()
                    + "\nTotal Classes: " + summary.getTotalClasses()
                    + "\nPresent: " + summary.getPresent()
                    + "\nAbsent: " + summary.getAbsent()
                    + "\nAttendance: " + summary.getPercentage() + "%");
        }
    }

    private void showQuests(int studentId) throws SQLException {
        List<Quest> quests = questService.getQuests(studentId);
        System.out.println("\n========== MY QUESTS ==========");
        if (quests.isEmpty()) {
            System.out.println("No quests available.");
            return;
        }
        for (Quest quest : quests) {
            System.out.println("\nQuest ID: " + quest.getId()
                    + "\nTitle: " + quest.getTitle()
                    + "\nDescription: " + quest.getDescription()
                    + "\nCategory: " + quest.getCategory()
                    + "\nXP Reward: " + quest.getXpReward()
                    + "\nKarma Reward: " + quest.getKarmaReward()
                    + "\nStatus: " + quest.getStatus());
        }

        int questId;
        try {
            questId = input.readInt("\nEnter Quest ID to update (0 to go back): ");
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid quest ID.");
            return;
        }
        if (questId == 0) {
            return;
        }

        String title = questService.getQuestTitle(questId);
        if (title == null) {
            System.out.println("Quest ID not found.");
            return;
        }

        System.out.println("\nSelected Quest: " + title);
        System.out.println("1. Mark as In Progress");
        System.out.println("2. Mark as Completed");
        System.out.println("0. Cancel");

        int action;
        try {
            action = input.readInt("Choose an action: ");
        } catch (NumberFormatException e) {
            System.out.println("Please enter 0, 1, or 2.");
            return;
        }
        if (action == 0) {
            System.out.println("No changes made.");
            return;
        }
        if (action != 1 && action != 2) {
            System.out.println("Invalid choice.");
            return;
        }

        String newStatus = action == 1 ? "In Progress" : "Completed";
        try {
            QuestService.UpdateResult result =
                    questService.updateStatus(studentId, questId, newStatus);
            if (result == QuestService.UpdateResult.ALREADY_COMPLETED) {
                System.out.println(
                        "This quest is already completed. Rewards cannot be claimed again.");
                return;
            }
            if (result == QuestService.UpdateResult.INVALID_STATUS) {
                System.out.println("Invalid choice.");
                return;
            }

            System.out.println("Quest status updated to: " + newStatus);
            if ("Completed".equals(newStatus)) {
                System.out.println(
                        "Quest completed! Your XP and Karma have been updated.");
            }
        } catch (SQLException e) {
            System.out.println("Could not update quest: " + e.getMessage());
        }
    }

    private void showLeaderboard(int studentId) throws SQLException {
        System.out.println("\n========== CAMPUSQUEST LEADERBOARD ==========");
        List<LeaderboardEntry> leaderboard = leaderboardService.getLeaderboard();
        if (leaderboard.isEmpty()) {
            System.out.println("Leaderboard is empty.");
            return;
        }
        int rank = 1;
        for (LeaderboardEntry entry : leaderboard) {
            String marker = entry.getStudentId() == studentId ? "  <-- YOU" : "";
            System.out.println(rank + ". " + entry.getStudentName()
                    + " | XP: " + entry.getTotalXp()
                    + " | Karma: " + entry.getTotalKarma()
                    + marker);
            rank++;
        }
    }

}
