
package CampusQuestBackend;

import java.sql.*;
import java.util.*;
import java.io.FileInputStream;

public class ConsoleRegistration {
    public static String selectedRole;

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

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

                System.out.println("\n===== CAMPUSQUEST REGISTRATION =====");

String role = selectedRole;

if (role == null ||
    (!role.equals("STUDENT") && !role.equals("TEACHER"))) {
    System.out.println("Invalid role selection!");
    return;
}

System.out.println("Registering as: " + role);

                System.out.print("Enter Full Name: ");
                String name = sc.nextLine().trim();

                System.out.print("Enter Email: ");
                String email = sc.nextLine().trim();

                System.out.print("Create Password: ");
                String password = sc.nextLine();

                System.out.print("Confirm Password: ");
                String confirmPassword = sc.nextLine();

                if (name.isEmpty() || email.isEmpty() ||
                    password.isEmpty()) {
                    System.out.println("Fields cannot be empty!");
                    return;
                }

                if (!password.equals(confirmPassword)) {
                    System.out.println("Passwords do not match!");
                    return;
                }

                if (password.length() < 8) {
                    System.out.println(
                        "Password must contain at least 8 characters!"
                    );
                    return;
                }

                String department;
                String skills = null;
                String github = null;
                String linkedin = null;
                String designation = null;
                Integer year = null;
                Integer semester = null;

                if (role.equals("STUDENT")) {

                    System.out.print("Enter Branch (CSE/ECE/etc.): ");
                    department = sc.nextLine().trim();

                    System.out.print("Enter Year (1-4): ");
                    year = Integer.parseInt(sc.nextLine());

                    System.out.print("Enter Semester (1-8): ");
                    semester = Integer.parseInt(sc.nextLine());

                    if (department.isEmpty() ||
                        year < 1 || year > 4 ||
                        semester < 1 || semester > 8) {
                        System.out.println("Invalid student details!");
                        return;
                    }

                    System.out.print("Enter Skills (optional): ");
                    skills = sc.nextLine();

                    System.out.print("Enter GitHub Link (optional): ");
                    github = sc.nextLine();

                    System.out.print("Enter LinkedIn Link (optional): ");
                    linkedin = sc.nextLine();

                } else {

                    System.out.print("Enter Department: ");
                    department = sc.nextLine().trim();

                    System.out.print("Enter Designation: ");
                    designation = sc.nextLine().trim();

                    if (department.isEmpty() || designation.isEmpty()) {
                        System.out.println(
                            "Department and designation are required!"
                        );
                        return;
                    }
                }

                LinkedHashSet<Integer> selectedSubjects =
                    new LinkedHashSet<>();

                if (role.equals("TEACHER")) {

                    System.out.println("\nAvailable Subjects:");

                    String subjectQuery =
                        "SELECT id, subject_name, subject_code FROM subjects";

                    try (Statement st = con.createStatement();
                         ResultSet rs = st.executeQuery(subjectQuery)) {


                        while (rs.next()) {
                            System.out.println(
                                rs.getInt("id") + ". " +
                                rs.getString("subject_name") + " (" +
                                rs.getString("subject_code") + ")"
                            );
                        }
                    }

                    System.out.print(
                        "Enter subject IDs separated by commas: "
                    );

                    String[] ids = sc.nextLine().split(",");

                    for (String id : ids) {
                        int subjectId = Integer.parseInt(id.trim());

                        String checkSubject =
                            "SELECT id FROM subjects WHERE id = ?";

                        try (PreparedStatement ps =
                                con.prepareStatement(checkSubject)) {

                            ps.setInt(1, subjectId);

                            try (ResultSet rs = ps.executeQuery()) {
                                if (!rs.next()) {
                                    System.out.println(
                                        "Invalid subject ID: " + subjectId
                                    );
                                    return;
                                }
                            }
                        }

                        selectedSubjects.add(subjectId);
                    }

                    if (selectedSubjects.isEmpty()) {
                        System.out.println("Select at least one subject!");
                        return;
                    }
                }

                con.setAutoCommit(false);

                try {
                    String checkEmail =
                        "SELECT id FROM users WHERE email = ?";

                    try (PreparedStatement ps =
                            con.prepareStatement(checkEmail)) {

                        ps.setString(1, email);

                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) {
                                System.out.println(
                                    "This email is already registered!"
                                );
                                con.rollback();
                                return;
                            }
                        }
                    }

                    String status = role.equals("STUDENT")
                        ? "APPROVED" : "PENDING";

                    String userQuery =
                        "INSERT INTO users " +
                        "(full_name, email, password, role, approval_status) " +
                        "VALUES (?, ?, ?, ?, ?)";

                    int userId;

                    try (PreparedStatement ps = con.prepareStatement(
                            userQuery, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, name);
                        ps.setString(2, email);

                        // Hash password using PBKDF2.
                        String hashedPassword =
                            PasswordUtil.hashPassword(password);

                        ps.setString(3, hashedPassword);
                        ps.setString(4, role);
                        ps.setString(5, status);

                        ps.executeUpdate();

                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (!keys.next()) {
                                throw new SQLException(
                                    "Could not get registered user ID."
                                );
                            }
                            userId = keys.getInt(1);
                        }
                    }

                    String profileQuery =
                        "INSERT INTO user_profiles " +
                        "(user_id, department, year_of_study, skills, " +
                        "github_link, linkedin_link, semester, designation) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

                    try (PreparedStatement ps =
                            con.prepareStatement(profileQuery)) {

                        ps.setInt(1, userId);
                        ps.setString(2, department);

                        if (year == null) {
                            ps.setNull(3, Types.INTEGER);
                        } else {
                            ps.setInt(3, year);
                        }

                        ps.setString(4, skills);
                        ps.setString(5, github);
                        ps.setString(6, linkedin);

                        if (semester == null) {
                            ps.setNull(7, Types.INTEGER);
                        } else {
                            ps.setInt(7, semester);
                        }

                        ps.setString(8, designation);
                        ps.executeUpdate();
                    }

                    if (role.equals("TEACHER")) {

                        String teacherQuery =
                            "INSERT INTO teacher_subjects " +
                            "(teacher_id, subject_id) VALUES (?, ?)";

                        try (PreparedStatement ps =
                                con.prepareStatement(teacherQuery)) {

                            for (int subjectId : selectedSubjects) {
                                ps.setInt(1, userId);
                                ps.setInt(2, subjectId);
                                ps.addBatch();
                            }

                            ps.executeBatch();
                        }
                    }

                    con.commit();

                    System.out.println("\nRegistration Successful!");
                    System.out.println("Welcome, " + name);
                    System.out.println("Your Role: " + role);

                    if (role.equals("TEACHER")) {
                        System.out.println(
                            "Your account is pending approval."
                        );
                    } else {
                        System.out.println("Your account is approved.");
                    }

                } catch (Exception e) {
                    con.rollback();
                    throw e;
                } finally {
                    con.setAutoCommit(true);
                }
            }

        } catch (Exception e) {
            System.out.println(
                "Registration Error: " + e.getMessage()
            );
        }

        sc.close();
    }
}
//cd backend
//.\mvnw.cmd compile
//java -cp "target/classes;$env:USERPROFILE\.m2\repository\com\mysql\mysql-connector-j\9.5.0\mysql-connector-j-9.5.0.jar" CampusQuestBackend.CampusQuest