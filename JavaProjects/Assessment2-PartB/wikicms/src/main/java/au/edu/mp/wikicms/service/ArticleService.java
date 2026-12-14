package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.Article;
import au.edu.mp.wikicms.model.ArticleForm;
import au.edu.mp.wikicms.model.Category;
import au.edu.mp.wikicms.repository.ArticleRepository;
import au.edu.mp.wikicms.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Business logic for articles: the read side used by the public pages and the
 * create / update / delete side used by the admin console.
 *
 * <p>Validation lives here rather than in the controller so that every caller
 * (a web form, a test, a future REST endpoint) is checked the same way. The
 * browser also validates, but that check is only a convenience for the user; the
 * server never trusts it.</p>
 */
@Service
public class ArticleService {

    /** Number of characters shown in the preview on the home page. */
    public static final int SUMMARY_LENGTH = 140;

    private static final int MIN_TITLE_LENGTH = 5;
    private static final int MAX_TITLE_LENGTH = 150;
    private static final int MIN_CONTENT_LENGTH = 20;

    private final ArticleRepository articleRepository;
    private final CategoryRepository categoryRepository;

    public ArticleService(ArticleRepository articleRepository,
                          CategoryRepository categoryRepository) {
        this.articleRepository = articleRepository;
        this.categoryRepository = categoryRepository;
    }

    /** Every article, newest first. */
    @Transactional(readOnly = true)
    public List<Article> listAll() {
        return articleRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * The most recent articles, used by the home page.
     *
     * @param limit maximum number of articles to return
     */
    @Transactional(readOnly = true)
    public List<Article> listRecent(int limit) {
        List<Article> all = articleRepository.findAllByOrderByCreatedAtDesc();
        return all.size() <= limit ? all : all.subList(0, limit);
    }

    /** All articles in one category, newest first. */
    @Transactional(readOnly = true)
    public List<Article> listByCategory(Long categoryId) {
        return articleRepository.findByCategoryIdOrderByCreatedAtDesc(categoryId);
    }

    /**
     * Load one article.
     *
     * @throws NotFoundException when no article has that id
     */
    @Transactional(readOnly = true)
    public Article getById(Long id) {
        return articleRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Article " + id + " was not found."));
    }

    /**
     * Create an article from the submitted form.
     *
     * @param form       title, body and chosen category
     * @param authorName username of the signed-in admin
     * @return the stored article, including its generated id
     */
    @Transactional
    public Article create(ArticleForm form, String authorName) {
        validate(form);
        Category category = findCategory(form.getCategoryId());
        Article article = new Article(form.getTitle().trim(),
                form.getContent().trim(), category, authorName);
        return articleRepository.save(article);
    }

    /**
     * Update an existing article.
     *
     * @throws NotFoundException      when the article or category is gone
     * @throws FormValidationException when the submitted values are invalid
     */
    @Transactional
    public Article update(Long id, ArticleForm form) {
        validate(form);
        Article article = getById(id);
        Category category = findCategory(form.getCategoryId());
        article.setTitle(form.getTitle().trim());
        article.setContent(form.getContent().trim());
        article.setCategory(category);
        // No explicit save(): inside a transaction the entity is managed by
        // Hibernate, so the change is flushed to the database at commit time.
        return article;
    }

    /** Remove an article from the database. */
    @Transactional
    public void delete(Long id) {
        Article article = getById(id);
        articleRepository.delete(article);
    }

    /** How many articles sit in a category. */
    @Transactional(readOnly = true)
    public long countByCategory(Long categoryId) {
        return articleRepository.countByCategoryId(categoryId);
    }

    /** Field-by-field validation shared by create and update. */
    private void validate(ArticleForm form) {
        Map<String, String> errors = new LinkedHashMap<>();

        String title = form.getTitle() == null ? "" : form.getTitle().trim();
        if (title.isEmpty()) {
            errors.put("title", "A title is required.");
        } else if (title.length() < MIN_TITLE_LENGTH) {
            errors.put("title", "The title needs at least " + MIN_TITLE_LENGTH + " characters.");
        } else if (title.length() > MAX_TITLE_LENGTH) {
            errors.put("title", "The title can be at most " + MAX_TITLE_LENGTH + " characters.");
        } else if (title.contains("<") || title.contains(">")) {
            // Angle brackets are refused here as well as in the browser, so a
            // request built without a browser still cannot store markup in a title.
            errors.put("title", "The title cannot contain angle brackets.");
        }

        String content = form.getContent() == null ? "" : form.getContent().trim();
        if (content.isEmpty()) {
            errors.put("content", "The article body is required.");
        } else if (content.length() < MIN_CONTENT_LENGTH) {
            errors.put("content",
                    "The article body needs at least " + MIN_CONTENT_LENGTH + " characters.");
        }

        if (form.getCategoryId() == null) {
            errors.put("categoryId", "Choose a category.");
        }

        if (!errors.isEmpty()) {
            throw new FormValidationException(errors);
        }
    }

    /** Resolve the category selected in the form. */
    private Category findCategory(Long categoryId) {
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException(
                        "Category " + categoryId + " was not found."));
    }
}
