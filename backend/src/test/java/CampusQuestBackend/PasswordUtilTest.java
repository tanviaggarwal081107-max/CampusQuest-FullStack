package CampusQuestBackend;

import CampusQuestBackend.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PasswordUtilTest {
    @Test
    void hashesAndVerifiesPassword() throws Exception {
        String hash = PasswordUtil.hashPassword("campusquest-pass");

        assertTrue(hash.startsWith("pbkdf2-sha256$600000$"));
        assertTrue(PasswordUtil.verifyPassword("campusquest-pass", hash));
        assertFalse(PasswordUtil.verifyPassword("incorrect-pass", hash));
    }

    @Test
    void rejectsMalformedHashes() throws Exception {
        assertFalse(PasswordUtil.verifyPassword("pass", "not-a-password-hash"));
        assertFalse(PasswordUtil.verifyPassword("pass", null));
    }
}
