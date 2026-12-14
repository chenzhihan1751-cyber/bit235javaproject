package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.Admin;
import au.edu.mp.wikicms.repository.AdminRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the login check in {@link AdminService}.
 *
 * <p>The repository is a Mockito mock, so these tests exercise only the service
 * logic: no database and no Spring context are started.</p>
 */
class AdminServiceTest {

    private static final String USERNAME = "1";
    private static final String PASSWORD = "1";

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private AdminRepository adminRepository;
    private AdminService adminService;

    @BeforeEach
    void setUp() {
        adminRepository = mock(AdminRepository.class);
        adminService = new AdminService(adminRepository, encoder);
    }

    @Test
    @DisplayName("the correct password signs the admin in")
    void correctPasswordIsAccepted() {
        Admin stored = new Admin(USERNAME, encoder.encode(PASSWORD), "Test Admin");
        when(adminRepository.findByUsername(USERNAME)).thenReturn(Optional.of(stored));

        Optional<Admin> result = adminService.authenticate(USERNAME, PASSWORD);

        assertTrue(result.isPresent(), "the admin should be found");
        assertEquals("Test Admin", result.get().getDisplayName());
    }

    @Test
    @DisplayName("a wrong password is rejected")
    void wrongPasswordIsRejected() {
        Admin stored = new Admin(USERNAME, encoder.encode(PASSWORD), "Test Admin");
        when(adminRepository.findByUsername(USERNAME)).thenReturn(Optional.of(stored));

        assertTrue(adminService.authenticate(USERNAME, "not-the-password").isEmpty());
    }

    @Test
    @DisplayName("an unknown username is rejected")
    void unknownUsernameIsRejected() {
        when(adminRepository.findByUsername("ghost")).thenReturn(Optional.empty());

        assertTrue(adminService.authenticate("ghost", PASSWORD).isEmpty());
        verify(adminRepository).findByUsername("ghost");
    }

    @Test
    @DisplayName("blank input is rejected without a database call")
    void blankInputSkipsTheRepository() {
        assertTrue(adminService.authenticate("", PASSWORD).isEmpty());
        assertTrue(adminService.authenticate(USERNAME, "   ").isEmpty());
        verifyNoInteractions(adminRepository);
    }

    @Test
    @DisplayName("the stored password is a hash, not the plain text")
    void passwordIsStoredAsAHash() {
        Admin admin = new Admin(USERNAME, adminService.hashPassword(PASSWORD), "Test Admin");

        assertNotEquals(PASSWORD, admin.getPasswordHash(), "plain text must never be stored");
        assertTrue(admin.getPasswordHash().startsWith("$2"), "BCrypt hashes start with $2");
        assertTrue(encoder.matches(PASSWORD, admin.getPasswordHash()));
        assertFalse(encoder.matches("wrong", admin.getPasswordHash()));
    }
}