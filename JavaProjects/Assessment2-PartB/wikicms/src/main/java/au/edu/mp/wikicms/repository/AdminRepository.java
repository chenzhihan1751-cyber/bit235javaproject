package au.edu.mp.wikicms.repository;

import au.edu.mp.wikicms.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository layer for admin accounts.
 *
 * <p>Spring Data JPA generates the SQL behind these methods at start-up, so no
 * implementation class is written by hand. Because the query is generated with
 * a bind parameter (?1) it is not built by gluing strings together, which is
 * what keeps it safe from SQL injection.</p>
 */
public interface AdminRepository extends JpaRepository<Admin, Long> {

    /**
     * Find an admin by login name.
     *
     * @param username the name typed into the login form
     * @return the matching admin, or empty when no such account exists
     */
    Optional<Admin> findByUsername(String username);
}