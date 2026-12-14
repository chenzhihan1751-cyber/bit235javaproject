package au.edu.mp.wikicms.repository;

import au.edu.mp.wikicms.model.Article;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Repository layer for articles.
 */
public interface ArticleRepository extends JpaRepository<Article, Long> {

    /** Newest first, used by the home page and the admin article list. */
    List<Article> findAllByOrderByCreatedAtDesc();

    /** Articles inside one category, used by "single category" page. */
    List<Article> findByCategoryIdOrderByCreatedAtDesc(Long categoryId);

    /** Number of articles in a category, shown on the category cards. */
    long countByCategoryId(Long categoryId);
}