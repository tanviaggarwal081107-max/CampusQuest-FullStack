package CampusQuestBackend;

import CampusQuestBackend.service.AuthService;
import CampusQuestBackend.service.QuestService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ServiceValidationTest {
    private final AuthService authService = new AuthService();
    private final QuestService questService = new QuestService();

    @Test
    void registrationValidationAcceptsCurrentRolesAndPasswordRules() {
        assertEquals(AuthService.RegistrationStatus.VALID_CREDENTIALS,
                authService.validateCredentials(
                        "Student Name", "student@example.test",
                        "campusquest-pass", "campusquest-pass", "STUDENT"));
        assertEquals(AuthService.RegistrationStatus.VALID_CREDENTIALS,
                authService.validateCredentials(
                        "Teacher Name", "teacher@example.test",
                        "campusquest-pass", "campusquest-pass", "TEACHER"));
    }

    @Test
    void registrationValidationRejectsInvalidRoleAndMismatchedPasswords() {
        assertEquals(AuthService.RegistrationStatus.INVALID_ROLE,
                authService.validateCredentials(
                        "Name", "user@example.test",
                        "campusquest-pass", "campusquest-pass", "ADMIN"));
        assertEquals(AuthService.RegistrationStatus.PASSWORD_MISMATCH,
                authService.validateCredentials(
                        "Name", "user@example.test",
                        "campusquest-pass", "different-pass", "STUDENT"));
    }

    @Test
    void profileValidationEnforcesStudentAndTeacherFields() {
        assertTrue(authService.isValidStudentDetails("CSE", 2, 4));
        assertFalse(authService.isValidStudentDetails("", 2, 4));
        assertFalse(authService.isValidStudentDetails("CSE", 5, 4));
        assertTrue(authService.isValidTeacherDetails(
                "Computer Science", "Professor"));
        assertFalse(authService.isValidTeacherDetails("", "Professor"));
    }

    @Test
    void questServiceRejectsStatusesNotOfferedByTheMenu() throws Exception {
        assertEquals(QuestService.UpdateResult.INVALID_STATUS,
                questService.updateStatus(1, 1, "Pending"));
    }
}
