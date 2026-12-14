package au.edu.mp.wikicms.repository;

import au.edu.mp.wikicms.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

/**
 * Repository layer for categories.
 */
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /** Alphabetical list used by the Categories page and the admin drop-down. */
    List<Category> findAllByOrderByNameAsc();

    /** Used by the service to reject a duplicate category name. */
    Optional<Category> findByNameIgnoreCase(String name);
}