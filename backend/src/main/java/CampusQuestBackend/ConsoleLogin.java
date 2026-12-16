
package CampusQuestBackend;

import java.sql.*;
import java.util.Scanner;
import java.util.Properties;
import java.io.FileInputStream;


public class ConsoleLogin {

    static Scanner sc = new Scanner(System.in);
    public static String selectedRole;

    public static void main(String[] args) {

        try {
            Properties properties = new Properties();
            properties.load(new FileInputStream(
                "src/main/resources/application.properties"
            ));

           Class.forName(properties.getProperty("db.driver"));

String url = properties.getProperty("db.url");
String dbUser = properties.getProperty("db.username");
String dbPassword = properties.getProperty("db.password");
            try (Connection con = DriverManager.getConnection(
                    url, dbUser, dbPassword)) {

                while (true) {

                    System.out.println("\n================================");
                    System.out.println("       CAMPUSQUEST LOGIN");
                    System.out.println("================================");

                    System.out.print("Enter Email: ");
                    String email = sc.nextLine().trim();

                    System.out.print("Enter Password: ");
                    String password = sc.nextLine();

                    String query =
                        "SELECT id, full_name, password, role, approval_status " +
                        "FROM users WHERE email = ?";

                    try (PreparedStatement ps = con.prepareStatement(query)) {

                        ps.setString(1, email);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                System.out.println("User not found!");
                                continue;
                            }

                            String storedPassword = rs.getString("password");

                           if (!PasswordUtil.verifyPassword(password, storedPassword)) {
    System.out.println("Incorrect Password!");
    continue;
}

                            String status = rs.getString("approval_status");

                            if (!"APPROVED".equals(status)) {
                                System.out.println(
                                    "Your account is pending approval."
                                );
                                continue;
                            }

                            int userId = rs.getInt("id");
                            String name = rs.getString("full_name");
                            String role = rs.getString("role");
                            if (selectedRole == null || !selectedRole.equals(role)) {
    System.out.println("This account is not registered as " + selectedRole + ".");
    continue;
}

                            System.out.println("\nLogin Successful!");
                            System.out.println("Welcome, " + name);

                            if (role.equals("STUDENT")) {
                                studentDashboard(con, userId, name);
                            } else if (role.equals("TEACHER")) {
                                teacherDashboard(con, userId, name);
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // ================= STUDENT DASHBOARD =================

    public static void studentDashboard(
        Connection con, int userId, String name
    ) throws SQLException {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       STUDENT DASHBOARD");
            System.out.println("================================");
            System.out.println("Welcome, " + name);
            System.out.println("--------------------------------");
            System.out.println("1. My Profile");
            System.out.println("2. My Subjects");
            System.out.println("3. My Timetable");
            System.out.println("4. My Assignments");
            System.out.println("5. My Attendance");
            System.out.println("6. My Quests");
            System.out.println("7. My Leaderboard");
            System.out.println("8. Logout");
            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

            switch (choice) {

                case 1:
                    showProfile(con, userId);
                    break;

                case 2:
                    showSubjects(con);
                    break;

                case 3:
                    showTimetable(con, userId, false);
                    break;

                case 4:
                    showAssignments(con, userId, false);
                    break;

                case 5:
                    showAttendance(con, userId);
                    break;

                case 6:
                    showQuests(con, userId);
                    break;

                case 7:
                    showLeaderboard(con, userId);
                    break;

                case 8:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= TEACHER DASHBOARD =================

    public static void teacherDashboard(
        Connection con, int userId, String name
    ) throws SQLException {

        while (true) {

            System.out.println("\n================================");
            System.out.println("       TEACHER DASHBOARD");
            System.out.println("================================");
            System.out.println("Welcome, " + name);
            System.out.println("--------------------------------");
            System.out.println("1. My Profile");
            System.out.println("2. My Subjects");
            System.out.println("3. My Timetable");
            System.out.println("4. My Assignments");
            System.out.println("5. Logout");
            System.out.print("Enter your choice: ");

            int choice;

            try {
                choice = Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number!");
                continue;
            }

            switch (choice) {

                case 1:
                    showProfile(con, userId);
                    break;

                case 2:
                    showTeacherSubjects(con, userId);
                    break;

                case 3:
                    showTimetable(con, userId, true);
                    break;

                case 4:
                    showAssignments(con, userId, true);
                    break;

                case 5:
                    System.out.println("Logging out...");
                    return;

                default:
                    System.out.println("Invalid choice!");
            }
        }
    }

    // ================= PROFILE =================

    public static void showProfile(
        Connection con, int userId
    ) throws SQLException {

        String query =
            "SELECT u.full_name, u.email, u.role, u.approval_status, " +
            "p.department, p.year_of_study, p.semester, " +
            "p.designation, p.skills, p.github_link, p.linkedin_link " +
            "FROM users u LEFT JOIN user_profiles p " +
            "ON u.id = p.user_id WHERE u.id = ?";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\n========== MY PROFILE ==========");

                    System.out.println("Name: " +
                        rs.getString("full_name"));

                    System.out.println("Email: " +
                        rs.getString("email"));

                    System.out.println("Role: " +
                        rs.getString("role"));

                    System.out.println("Account Status: " +
                        rs.getString("approval_status"));

                    System.out.println("Department / Branch: " +
                        rs.getString("department"));

                    System.out.println("Year: " +
                        rs.getObject("year_of_study"));

                    System.out.println("Semester: " +
                        rs.getObject("semester"));

                    System.out.println("Designation: " +
                        rs.getString("designation"));

                    System.out.println("Skills: " +
                        rs.getString("skills"));

                    System.out.println("GitHub: " +
                        rs.getString("github_link"));

                    System.out.println("LinkedIn: " +
                        rs.getString("linkedin_link"));
                }
            }
        }
    }

    // ================= SUBJECTS =================

    public static void showSubjects(Connection con)
        throws SQLException {

        String query =
            "SELECT id, subject_name, subject_code, semester " +
            "FROM subjects ORDER BY semester";

        System.out.println("\n========== AVAILABLE SUBJECTS ==========");

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            while (rs.next()) {

                System.out.println(
                    rs.getInt("id") + ". " +
                    rs.getString("subject_name") +
                    " | Code: " + rs.getString("subject_code") +
                    " | Semester: " + rs.getInt("semester")
                );
            }
        }
    }

    // ================= TEACHER SUBJECTS =================

    public static void showTeacherSubjects(
        Connection con, int teacherId
    ) throws SQLException {

        String query =
            "SELECT s.subject_name, s.subject_code, s.semester " +
            "FROM teacher_subjects ts " +
            "JOIN subjects s ON ts.subject_id = s.id " +
            "WHERE ts.teacher_id = ?";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, teacherId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== MY SUBJECTS ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                        rs.getString("subject_name") +
                        " | " + rs.getString("subject_code") +
                        " | Semester: " + rs.getInt("semester")
                    );
                }

                if (!found) {
                    System.out.println("No subjects assigned yet.");
                }
            }
        }
    }

    // ================= TIMETABLE =================

    public static void showTimetable(
        Connection con, int userId, boolean teacherView
    ) throws SQLException {

        String query =
            "SELECT s.subject_name, u.full_name, t.day_of_week, " +
            "t.start_time, t.end_time, t.room " +
            "FROM timetable t " +
            "JOIN subjects s ON t.subject_id = s.id " +
            "LEFT JOIN users u ON t.teacher_id = u.id ";

        if (teacherView) {
            query += "WHERE t.teacher_id = ? ";
        }

        query +=
            "ORDER BY FIELD(t.day_of_week, " +
            "'Monday','Tuesday','Wednesday','Thursday','Friday','Saturday')";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            if (teacherView) {
                ps.setInt(1, userId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== TIMETABLE ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                        "\nDay: " + rs.getString("day_of_week") +
                        "\nSubject: " + rs.getString("subject_name") +
                        "\nTeacher: " + rs.getString("full_name") +
                        "\nTime: " + rs.getString("start_time") +
                        " - " + rs.getString("end_time") +
                        "\nRoom: " + rs.getString("room")
                    );
                }

                if (!found) {
                    System.out.println("No timetable records found.");
                }
            }
        }
    }

    // ================= ASSIGNMENTS =================

    public static void showAssignments(
        Connection con, int userId, boolean teacherView
    ) throws SQLException {

        String query =
            "SELECT a.title, a.description, s.subject_name, " +
            "a.due_date FROM assignments a " +
            "JOIN subjects s ON a.subject_id = s.id ";

        if (teacherView) {
            query += "WHERE a.teacher_id = ? ";
        }

        query += "ORDER BY a.due_date";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            if (teacherView) {
                ps.setInt(1, userId);
            }

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== ASSIGNMENTS ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                        "\nTitle: " + rs.getString("title") +
                        "\nSubject: " + rs.getString("subject_name") +
                        "\nDescription: " + rs.getString("description") +
                        "\nDue Date: " + rs.getString("due_date")
                    );
                }

                if (!found) {
                    System.out.println("No assignments found.");
                }
            }
        }
    }

    // ================= ATTENDANCE =================

    public static void showAttendance(
        Connection con, int studentId
    ) throws SQLException {

        String query =
            "SELECT s.subject_name, COUNT(*) AS total, " +
            "SUM(CASE WHEN a.status = 'Present' THEN 1 ELSE 0 END) AS present, " +
            "SUM(CASE WHEN a.status = 'Absent' THEN 1 ELSE 0 END) AS absent, " +
            "ROUND(100.0 * SUM(CASE WHEN a.status = 'Present' " +
            "THEN 1 ELSE 0 END) / COUNT(*), 2) AS percentage " +
            "FROM attendance a " +
            "JOIN subjects s ON a.subject_id = s.id " +
            "WHERE a.student_id = ? " +
            "GROUP BY s.id, s.subject_name";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== MY ATTENDANCE ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                        "\nSubject: " + rs.getString("subject_name") +
                        "\nTotal Classes: " + rs.getInt("total") +
                        "\nPresent: " + rs.getInt("present") +
                        "\nAbsent: " + rs.getInt("absent") +
                        "\nAttendance: " +
                        rs.getDouble("percentage") + "%"
                    );
                }

                if (!found) {
                    System.out.println(
                        "No attendance records found for your account."
                    );
                }
            }
        }
    }

    // ================= QUESTS =================

    public static void showQuests(
        Connection con, int studentId
    ) throws SQLException {

        String query =
            "SELECT q.id, q.title, q.description, q.category, " +
            "q.xp_reward, q.karma_reward, " +
            "COALESCE(sq.status, 'Not Started') AS quest_status " +
            "FROM quests q " +
            "LEFT JOIN student_quests sq " +
            "ON q.id = sq.quest_id AND sq.student_id = ? " +
            "ORDER BY q.id";

        try (PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, studentId);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println("\n========== MY QUESTS ==========");

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println(
                        "\nQuest ID: " + rs.getInt("id") +
                        "\nTitle: " + rs.getString("title") +
                        "\nDescription: " + rs.getString("description") +
                        "\nCategory: " + rs.getString("category") +
                        "\nXP Reward: " + rs.getInt("xp_reward") +
                        "\nKarma Reward: " + rs.getInt("karma_reward") +
                        "\nStatus: " + rs.getString("quest_status")
                    );
                }

                if (!found) {
                    System.out.println("No quests available.");
                    return;
                }
            }
        }

        System.out.print("\nEnter Quest ID to update (0 to go back): ");

        int questId;

        try {
            questId = Integer.parseInt(sc.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Please enter a valid quest ID.");
            return;
        }

        if (questId == 0) {
            return;
        }

        // Check whether the selected quest exists.
        String checkQuest = "SELECT title FROM quests WHERE id = ?";
        String questTitle;

        try (PreparedStatement ps = con.prepareStatement(checkQuest)) {

            ps.setInt(1, questId);

            try (ResultSet rs = ps.executeQuery()) {

                if (!rs.next()) {
                    System.out.println("Quest ID not found.");
                    return;
                }

                questTitle = rs.getString("title");
            }
        }

        System.out.println("\nSelected Quest: " + questTitle);
        System.out.println("1. Mark as In Progress");
        System.out.println("2. Mark as Completed");
        System.out.println("0. Cancel");
        System.out.print("Choose an action: ");

        int action;

        try {
            action = Integer.parseInt(sc.nextLine().trim());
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

        String newStatus =
            action == 1 ? "In Progress" : "Completed";

        boolean oldAutoCommit = con.getAutoCommit();

        try {
            con.setAutoCommit(false);

            String currentStatus = null;

            String findStudentQuest =
                "SELECT status FROM student_quests " +
                "WHERE student_id = ? AND quest_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(findStudentQuest)) {

                ps.setInt(1, studentId);
                ps.setInt(2, questId);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        currentStatus = rs.getString("status");
                    }
                }
            }

            if ("Completed".equals(currentStatus)) {
                con.rollback();

                System.out.println(
                    "This quest is already completed. Rewards cannot be claimed again."
                );

                return;
            }

            // Create a Pending record for a student's first attempt.
            // Updating it to Completed allows the database trigger to run.
            if (currentStatus == null) {

                String insert =
                    "INSERT INTO student_quests " +
                    "(student_id, quest_id, status) " +
                    "VALUES (?, ?, 'Pending')";

                try (PreparedStatement ps =
                         con.prepareStatement(insert)) {

                    ps.setInt(1, studentId);
                    ps.setInt(2, questId);
                    ps.executeUpdate();
                }
            }

            String update =
                "UPDATE student_quests " +
                "SET status = ?, " +
                "completed_at = CASE WHEN ? = 'Completed' " +
                "THEN CURRENT_TIMESTAMP ELSE NULL END " +
                "WHERE student_id = ? AND quest_id = ?";

            try (PreparedStatement ps =
                     con.prepareStatement(update)) {

                ps.setString(1, newStatus);
                ps.setString(2, newStatus);
                ps.setInt(3, studentId);
                ps.setInt(4, questId);

                ps.executeUpdate();
            }

            con.commit();

            System.out.println(
                "Quest status updated to: " + newStatus
            );

            if ("Completed".equals(newStatus)) {
                System.out.println(
                    "Quest completed! Your XP and Karma have been updated."
                );
            }

        } catch (SQLException e) {

            con.rollback();

            System.out.println(
                "Could not update quest: " + e.getMessage()
            );

        } finally {
            con.setAutoCommit(oldAutoCommit);
        }
    }

    // ================= LEADERBOARD =================

    public static void showLeaderboard(
        Connection con, int studentId
    ) throws SQLException {

        String query =
            "SELECT u.full_name, l.student_id, " +
            "l.total_xp, l.total_karma " +
            "FROM leaderboard l " +
            "JOIN users u ON l.student_id = u.id " +
            "ORDER BY l.total_xp DESC, l.total_karma DESC";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(query)) {

            System.out.println(
                "\n========== CAMPUSQUEST LEADERBOARD =========="
            );

            int rank = 1;
            boolean found = false;

            while (rs.next()) {
                found = true;

                String marker =
                    rs.getInt("student_id") == studentId
                    ? "  <-- YOU" : "";

                System.out.println(
                    rank + ". " + rs.getString("full_name") +
                    " | XP: " + rs.getInt("total_xp") +
                    " | Karma: " + rs.getInt("total_karma") +
                    marker
                );

                rank++;
            }

            if (!found) {
                System.out.println("Leaderboard is empty.");
            }
        }
    }
}
