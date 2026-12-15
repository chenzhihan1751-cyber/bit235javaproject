package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.Admin;
import au.edu.mp.wikicms.repository.AdminRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Login checks and admin accounts.
 */
@Service
public class AdminService {

    /**
     * Shortest password accepted for an admin account. Deliberately 1 because
     * the brief asks for a test account whose username and password are both
     * "1". The admin account form asks for six characters in the browser.
     */
    private static final int MIN_PASSWORD_LENGTH = 1;

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(AdminRepository adminRepository, PasswordEncoder passwordEncoder) {
        this.adminRepository = adminRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Returns the admin when the password matches, otherwise empty.
     */
    public Optional<Admin> authenticate(String rawUsername, String rawPassword) {
        // no point hitting the database with empty input
        if (isBlank(rawUsername) || isBlank(rawPassword)) {
            return Optional.empty();
        }

        Optional<Admin> account = adminRepository.findByUsername(rawUsername.trim());
        if (account.isEmpty()) {
            // same answer as a wrong password, so user names cannot be probed
            return Optional.empty();
        }

        Admin admin = account.get();
        // salt comes out of the stored hash, so the same password hashes
        // differently every time and both still verify
        boolean matches = passwordEncoder.matches(rawPassword, admin.getPasswordHash());
        return matches ? Optional.of(admin) : Optional.empty();
    }

    /** Every admin account, sorted by username. */
    @Transactional(readOnly = true)
    public List<Admin> listAll() {
        return adminRepository.findAll(Sort.by("username"));
    }

    /** Load one admin account, or raise the not-found error. */
    @Transactional(readOnly = true)
    public Admin getById(Long id) {
        return adminRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Admin account " + id + " was not found."));
    }

    /**
     * Create a new admin.
     */
    @Transactional
    public Admin createAdmin(String username, String rawPassword, String displayName) {
        if (isBlank(username)) {
            throw new FormValidationException("username", "A username is required.");
        }
        if (rawPassword == null || rawPassword.length() < MIN_PASSWORD_LENGTH) {
            throw new FormValidationException("password", "A password is required.");
        }
        if (isBlank(displayName)) {
            throw new FormValidationException("displayName", "A display name is required.");
        }
        String name = username.trim();
        if (adminRepository.findByUsername(name).isPresent()) {
            throw new FormValidationException("username", "That username already exists.");
        }
        Admin admin = new Admin(name, hashPassword(rawPassword), displayName.trim());
        return adminRepository.save(admin);
    }

    /**
     * Remove an admin account. The account you are signed in with cannot be
     * deleted, and neither can the last remaining admin.
     */
    @Transactional
    public void deleteAccount(Long id, String signedInUsername) {
        Admin admin = getById(id);
        if (admin.getUsername().equals(signedInUsername)) {
            throw new FormValidationException("account",
                    "You cannot delete the account you are signed in with.");
        }
        if (adminRepository.count() <= 1) {
            throw new FormValidationException("account", "At least one admin account must remain.");
        }
        adminRepository.delete(admin);
    }

    /**
     * Hash a plain-text password.
     */
    public String hashPassword(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}