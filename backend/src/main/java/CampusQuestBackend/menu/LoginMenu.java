package CampusQuestBackend.menu;

import CampusQuestBackend.model.User;
import CampusQuestBackend.service.AuthService;
import CampusQuestBackend.util.ConsoleInput;
import java.security.GeneralSecurityException;
import java.sql.SQLException;

public class LoginMenu {
    private final String selectedRole;
    private final ConsoleInput input;
    private final AuthService authService = new AuthService();
    private final StudentDashboard studentDashboard;
    private final TeacherDashboard teacherDashboard;

    public LoginMenu(String selectedRole, ConsoleInput input) {
        this.selectedRole = selectedRole;
        this.input = input;
        studentDashboard = new StudentDashboard(input);
        teacherDashboard = new TeacherDashboard(input);
    }

    public void run() {
        try {
            while (true) {
                System.out.println("\n================================");
                System.out.println("       CAMPUSQUEST LOGIN");
                System.out.println("================================");

                String email = input.readLine("Enter Email: ").trim();
                String password = input.readLine("Enter Password: ");

                AuthService.LoginResult result =
                        authService.login(email, password, selectedRole);
                if (result.getStatus() != AuthService.LoginStatus.SUCCESS) {
                    showLoginMessage(result.getStatus());
                    continue;
                }

                User user = result.getUser();
                System.out.println("\nLogin Successful!");
                System.out.println("Welcome, " + user.getFullName());

                if ("STUDENT".equals(user.getRole())) {
                    studentDashboard.run(user);
                } else if ("TEACHER".equals(user.getRole())) {
                    teacherDashboard.run(user);
                }
            }
        } catch (SQLException | GeneralSecurityException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void showLoginMessage(AuthService.LoginStatus status) {
        switch (status) {
            case USER_NOT_FOUND:
                System.out.println("User not found!");
                break;
            case INCORRECT_PASSWORD:
                System.out.println("Incorrect Password!");
                break;
            case PENDING_APPROVAL:
                System.out.println("Your account is pending approval.");
                break;
            case ROLE_MISMATCH:
                System.out.println(
                        "This account is not registered as " + selectedRole + ".");
                break;
            case SUCCESS:
                break;
            default:
                throw new IllegalStateException("Unknown login status.");
        }
    }
}
