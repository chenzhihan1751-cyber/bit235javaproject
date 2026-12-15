package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.RegisterForm;
import au.edu.mp.wikicms.model.User;
import au.edu.mp.wikicms.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests for registration and sign-in of readers.
 */
class UserServiceTest {

    private final PasswordEncoder encoder = new BCryptPasswordEncoder();

    private UserRepository userRepository;
    private UserService userService;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        userService = new UserService(userRepository, encoder);
        when(userRepository.save(any(User.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    @DisplayName("a valid registration stores a hashed password")
    void validRegistrationHashesThePassword() {
        User saved = userService.register(form("zhihan", "123456", "123456"));

        assertNotEquals("123456", saved.getPasswordHash());
        assertTrue(saved.getPasswordHash().startsWith("$2"));
        assertTrue(encoder.matches("123456", saved.getPasswordHash()));
        assertEquals("zhihan", saved.getUsername());
    }

    @Test
    @DisplayName("the two passwords must match")
    void mismatchedPasswordsAreRejected() {
        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> userService.register(form("zhihan", "123456", "something")));

        assertTrue(ex.getFieldErrors().containsKey("confirmPassword"));
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("a short password is refused")
    void shortPasswordIsRefused() {
        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> userService.register(form("zhihan", "123", "123")));

        assertTrue(ex.getFieldErrors().containsKey("password"));
    }

    @Test
    @DisplayName("a username that is already taken is refused")
    void duplicateUsernameIsRefused() {
        when(userRepository.findByUsername("zhihan"))
                .thenReturn(Optional.of(new User("zhihan", "hash", "Zhihan")));

        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> userService.register(form("zhihan", "123456", "123456")));

        assertTrue(ex.getFieldErrors().containsKey("username"));
    }

    @Test
    @DisplayName("the right password signs the reader in")
    void correctPasswordSignsIn() {
        User stored = new User("reader", encoder.encode("123456"), "Reader");
        when(userRepository.findByUsername("reader")).thenReturn(Optional.of(stored));

        assertTrue(userService.authenticate("reader", "123456").isPresent());
    }

    @Test
    @DisplayName("a wrong password is rejected")
    void wrongPasswordIsRejected() {
        User stored = new User("reader", encoder.encode("123456"), "Reader");
        when(userRepository.findByUsername("reader")).thenReturn(Optional.of(stored));

        assertTrue(userService.authenticate("reader", "nope").isEmpty());
    }

    @Test
    @DisplayName("a username with spaces or symbols is refused")
    void invalidUsernameIsRefused() {
        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> userService.register(form("bad name!", "123456", "123456")));

        assertTrue(ex.getFieldErrors().containsKey("username"));
    }

    private RegisterForm form(String username, String password, String confirm) {
        RegisterForm form = new RegisterForm();
        form.setUsername(username);
        form.setDisplayName("Test Reader");
        form.setPassword(password);
        form.setConfirmPassword(confirm);
        return form;
    }
}
