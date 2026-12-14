package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.Admin;
import au.edu.mp.wikicms.repository.AdminRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * Business logic for administrator accounts and the login check.
 *
 * <p>This is the class that makes password hashing real: a password arrives as
 * plain text, is hashed with BCrypt by the encoder, and only the hash is saved.
 * The original password is never written to the database.</p>
 */
@Service
public class AdminService {

    /** BCrypt hashes are 60 characters; 100 leaves head room for future formats. */
    private static final int MIN_PASSWORD_LENGTH = 1;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Check a username and password against the stored hash.
     *
     * @param rawUsername name typed into the login form
     * @param rawPassword plain-text password typed into the login form
     * @return the admin when the credentials are correct, otherwise empty
     */
    public Optional<Admin> authenticate(String rawUsername, String rawPassword) {
        // Empty input can never match, and returning early avoids a database call.
        if (isBlank(rawUsername) || isBlank(rawPassword)) {
            return Optional.empty();
        }

        Optional<Admin> account = adminRepository.findByUsername(rawUsername.trim());
        if (account.isEmpty()) {
            // Same result as a wrong password: the caller cannot tell which part
            // was wrong, so an attacker learns nothing about valid user names.
            return Optional.empty();
        }

        Admin admin = account.get();
        // BCrypt compares the submitted password with the stored hash. The salt
        // is read out of the stored value, so the same password hashed twice
        // gives two different strings and both still verify.
        boolean matches = passwordEncoder.matches(rawPassword, admin.getPasswordHash());
        return matches ? Optional.of(admin) : Optional.empty();
    }

    /**
     * Create a new admin. Only used by the seeder and by tests at the moment,
     * but it keeps hashing in one place.
     *
     * @param username    login name
     * @param rawPassword plain-text password, hashed before it is saved
     * @param displayName name shown in the navigation bar
     * @return the saved admin
     */
    public Admin createAdmin(String username, String rawPassword, String displayName) {
        if (isBlank(username)) {
            throw new FormValidationException("username", "A username is required.");
        }
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new FormValidationException("password", "A password is required.");
        }
        if (adminRepository.findByUsername(username.trim()).isPresent()) {
            throw new FormValidationException("username", "That username already exists.");
        }
        Admin admin = new Admin(username.trim(), hashPassword(rawPassword), displayName);
        return adminRepository.save(admin);
    }

    /**
     * Hash a plain-text password.
     *
     * @param rawPassword the password as typed by the user
     * @return a BCrypt hash that includes a random salt
     */
    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    /** Small helper so the checks above stay readable. */
    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}