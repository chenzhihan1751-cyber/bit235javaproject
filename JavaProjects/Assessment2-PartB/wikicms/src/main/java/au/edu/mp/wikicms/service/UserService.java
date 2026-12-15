package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.RegisterForm;
import au.edu.mp.wikicms.model.User;
import au.edu.mp.wikicms.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Registration and sign-in for readers.
 */
@Service
public class UserService {

    private static final int MIN_USERNAME_LENGTH = 3;
    private static final int MAX_USERNAME_LENGTH = 30;
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final int MAX_DISPLAY_NAME_LENGTH = 80;
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_]{3,30}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Create a reader account after checking every field.
     */
    @Transactional
    public User register(RegisterForm form) {
        validate(form);
        User user = new User(form.getUsername().trim(),
                passwordEncoder.encode(form.getPassword()),
                form.getDisplayName().trim());
        return userRepository.save(user);
    }

    /**
     * Returns the user when the password matches, otherwise empty.
     */
    public Optional<User> authenticate(String rawUsername, String rawPassword) {
        if (rawUsername == null || rawUsername.trim().isEmpty()
                || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        Optional<User> account = userRepository.findByUsername(rawUsername.trim());
        if (account.isEmpty()) {
            return Optional.empty();
        }
        User user = account.get();
        return passwordEncoder.matches(rawPassword, user.getPasswordHash())
                ? Optional.of(user) : Optional.empty();
    }

    private void validate(RegisterForm form) {
        Map<String, String> errors = new LinkedHashMap<>();

        String username = form.getUsername() == null ? "" : form.getUsername().trim();
        if (username.isEmpty()) {
            errors.put("username", "A username is required.");
        } else if (!USERNAME_PATTERN.matcher(username).matches()) {
            errors.put("username", "The username needs " + MIN_USERNAME_LENGTH + " to "
                    + MAX_USERNAME_LENGTH + " letters, digits or underscores.");
        } else if (userRepository.findByUsername(username).isPresent()) {
            errors.put("username", "That username is already taken.");
        }

        String displayName = form.getDisplayName() == null ? "" : form.getDisplayName().trim();
        if (displayName.isEmpty()) {
            errors.put("displayName", "A display name is required.");
        } else if (displayName.length() > MAX_DISPLAY_NAME_LENGTH) {
            errors.put("displayName", "The display name can be at most "
                    + MAX_DISPLAY_NAME_LENGTH + " characters.");
        }

        String password = form.getPassword() == null ? "" : form.getPassword();
        if (password.isEmpty()) {
            errors.put("password", "A password is required.");
        } else if (password.length() < MIN_PASSWORD_LENGTH) {
            errors.put("password", "The password needs at least " + MIN_PASSWORD_LENGTH + " characters.");
        }

        String confirm = form.getConfirmPassword() == null ? "" : form.getConfirmPassword();
        if (password.length() >= MIN_PASSWORD_LENGTH && !password.equals(confirm)) {
            errors.put("confirmPassword", "The two passwords do not match.");
        }

        if (!errors.isEmpty()) {
            throw new FormValidationException(errors);
        }
    }
}