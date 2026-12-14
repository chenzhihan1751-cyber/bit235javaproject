package au.edu.mp.wikicms.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/**
 * One administrator who is allowed to sign in to the admin console.
 *
 * <p>The password is never stored as plain text. The column below holds a
 * BCrypt hash, which is a one-way value: the original password cannot be read
 * back out of it. At login the submitted password is hashed again and the two
 * hashes are compared.</p>
 */
@Entity
@Table(name = "admins")
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Login name. Unique so two admins cannot share an account. */
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    /**
     * BCrypt hash of the password, for example
     * "$2a$10$...". Length 100 leaves room for the salt and the cost factor.
     */
    @Column(nullable = false, length = 100)
    private String passwordHash;

    /** Name shown in the navigation bar once the admin is signed in. */
    @Column(nullable = false, length = 80)
    private String displayName;

    /** Required by JPA. */
    protected Admin() {
    }

    public Admin(String username, String passwordHash, String displayName) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.displayName = displayName;
    }

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }
}