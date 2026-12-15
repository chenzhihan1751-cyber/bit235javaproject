package au.edu.mp.wikicms.repository;

import au.edu.mp.wikicms.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

/**
 * Repository layer for registered readers.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /** Used at login and to reject a duplicate username at registration. */
    Optional<User> findByUsername(String username);
}