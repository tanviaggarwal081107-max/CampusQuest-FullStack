package CampusQuestBackend.menu;

import CampusQuestBackend.model.Student;
import CampusQuestBackend.model.Subject;
import CampusQuestBackend.model.Teacher;
import CampusQuestBackend.service.AcademicService;
import CampusQuestBackend.service.AuthService;
import CampusQuestBackend.util.ConsoleInput;
import java.security.GeneralSecurityException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class RegistrationMenu {
    private final String selectedRole;
    private final ConsoleInput input;
    private final AuthService authService = new AuthService();
    private final AcademicService academicService = new AcademicService();

    public RegistrationMenu(String selectedRole, ConsoleInput input) {
        this.selectedRole = selectedRole;
        this.input = input;
    }

    public void run() {
        try {
            System.out.println("\n===== CAMPUSQUEST REGISTRATION =====");

            if (!authService.isSupportedRole(selectedRole)) {
                System.out.println("Invalid role selection!");
                return;
            }

            System.out.println("Registering as: " + selectedRole);

            String name = input.readLine("Enter Full Name: ").trim();
            String email = input.readLine("Enter Email: ").trim();
            String password = input.readLine("Create Password: ");
            String confirmPassword = input.readLine("Confirm Password: ");

            AuthService.RegistrationStatus credentialStatus =
                    authService.validateCredentials(
                            name, email, password, confirmPassword, selectedRole);
            if (credentialStatus != AuthService.RegistrationStatus.VALID_CREDENTIALS) {
                showRegistrationError(credentialStatus);
                return;
            }

            Student student = null;
            Teacher teacher = null;
            if ("STUDENT".equals(selectedRole)) {
                student = readStudentDetails();
                if (student == null) {
                    return;
                }
            } else {
                teacher = readTeacherDetails();
                if (teacher == null) {
                    return;
                }
            }

            AuthService.RegistrationStatus registrationStatus =
                    authService.register(name, email, password, confirmPassword,
                            selectedRole, student, teacher);
            if (registrationStatus != AuthService.RegistrationStatus.REGISTERED) {
                showRegistrationError(registrationStatus);
                return;
            }

            System.out.println("\nRegistration Successful!");
            System.out.println("Welcome, " + name);
            System.out.println("Your Role: " + selectedRole);

            if ("TEACHER".equals(selectedRole)) {
                System.out.println("Your account is pending approval.");
            } else {
                System.out.println("Your account is approved.");
            }
        } catch (SQLException | GeneralSecurityException | NumberFormatException e) {
            System.out.println("Registration Error: " + e.getMessage());
        }
    }

    private Student readStudentDetails() {
        String department = input.readLine("Enter Branch (CSE/ECE/etc.): ").trim();
        int year = input.readInt("Enter Year (1-4): ");
        int semester = input.readInt("Enter Semester (1-8): ");

        if (!authService.isValidStudentDetails(department, year, semester)) {
            System.out.println("Invalid student details!");
            return null;
        }

        String skills = input.readLine("Enter Skills (optional): ");
        return new Student(department, year, semester, skills);
    }

    private void showRegistrationError(AuthService.RegistrationStatus status) {
        switch (status) {
            case INVALID_ROLE:
                System.out.println("Invalid role selection!");
                break;
            case EMPTY_FIELDS:
                System.out.println("Fields cannot be empty!");
                break;
            case PASSWORD_MISMATCH:
                System.out.println("Passwords do not match!");
                break;
            case PASSWORD_TOO_SHORT:
                System.out.println("Password must contain at least 8 characters!");
                break;
            case INVALID_PROFILE:
                if ("TEACHER".equals(selectedRole)) {
                    System.out.println("Department and designation are required!");
                } else {
                    System.out.println("Invalid student details!");
                }
                break;
            case EMAIL_EXISTS:
                System.out.println("This email is already registered!");
                break;
            case VALID_CREDENTIALS:
            case REGISTERED:
                break;
            default:
                throw new IllegalStateException("Unknown registration status.");
        }
    }

    private Teacher readTeacherDetails() throws SQLException {
        String department = input.readLine("Enter Department: ").trim();
        String designation = input.readLine("Enter Designation: ").trim();

        if (!authService.isValidTeacherDetails(department, designation)) {
            System.out.println("Department and designation are required!");
            return null;
        }

        List<Subject> availableSubjects =
                academicService.getAvailableSubjects();
        System.out.println("\nAvailable Subjects:");
        Set<Integer> availableSubjectIds = new LinkedHashSet<>();
        for (Subject subject : availableSubjects) {
            availableSubjectIds.add(subject.getId());
            System.out.println(subject.getId() + ". " + subject.getName()
                    + " (" + subject.getCode() + ")");
        }

        String[] enteredIds = input.readLine(
                "Enter subject IDs separated by commas: ").split(",");
        Set<Integer> selectedSubjects = new LinkedHashSet<>();
        for (String enteredId : enteredIds) {
            int subjectId = Integer.parseInt(enteredId.trim());
            if (!availableSubjectIds.contains(subjectId)) {
                System.out.println("Invalid subject ID: " + subjectId);
                return null;
            }
            selectedSubjects.add(subjectId);
        }

        if (selectedSubjects.isEmpty()) {
            System.out.println("Select at least one subject!");
            return null;
        }

        List<Integer> subjectIds = new ArrayList<>(selectedSubjects);
        return new Teacher(department, designation, subjectIds);
    }
}
