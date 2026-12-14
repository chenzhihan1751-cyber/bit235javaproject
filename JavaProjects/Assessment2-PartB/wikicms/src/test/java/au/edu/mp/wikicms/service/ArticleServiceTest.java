package au.edu.mp.wikicms.service;

import au.edu.mp.wikicms.model.Article;
import au.edu.mp.wikicms.model.ArticleForm;
import au.edu.mp.wikicms.model.Category;
import au.edu.mp.wikicms.repository.ArticleRepository;
import au.edu.mp.wikicms.repository.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Unit tests for the article rules in {@link ArticleService}: validation,
 * creation and deletion.
 */
class ArticleServiceTest {

    private ArticleRepository articleRepository;
    private CategoryRepository categoryRepository;
    private ArticleService articleService;
    private Category category;

    @BeforeEach
    void setUp() {
        articleRepository = mock(ArticleRepository.class);
        categoryRepository = mock(CategoryRepository.class);
        articleService = new ArticleService(articleRepository, categoryRepository);
        category = new Category("Spring Boot", "Controllers, services and repositories.");
        when(articleRepository.save(any(Article.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    @DisplayName("an article with no title is rejected")
    void emptyTitleIsRejected() {
        ArticleForm form = form("   ", "A body that is long enough to pass the length check.", 1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> articleService.create(form, "zhihan"));

        assertTrue(ex.getFieldErrors().containsKey("title"));
        verify(articleRepository, never()).save(any(Article.class));
    }

    @Test
    @DisplayName("a body shorter than twenty characters is rejected")
    void shortBodyIsRejected() {
        ArticleForm form = form("Short body", "too short", 1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> articleService.create(form, "zhihan"));

        assertTrue(ex.getFieldErrors().containsKey("content"));
    }

    @Test
    @DisplayName("a missing category is reported as a field error")
    void missingCategoryIsRejected() {
        ArticleForm form = form("A valid title", "A body that is long enough to pass the check.", null);

        FormValidationException ex = assertThrows(FormValidationException.class,
                () -> articleService.create(form, "zhihan"));

        assertTrue(ex.getFieldErrors().containsKey("categoryId"));
    }

    @Test
    @DisplayName("a valid form is saved with its category and author")
    void validFormIsSaved() {
        ArticleForm form = form("Reading a Spring MVC request",
                "The request reaches the DispatcherServlet before any controller runs.", 1L);
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        Article saved = articleService.create(form, "zhihan");

        assertEquals("Reading a Spring MVC request", saved.getTitle());
        assertEquals(category, saved.getCategory());
        assertEquals("zhihan", saved.getAuthorName());
        verify(articleRepository).save(any(Article.class));
    }

    @Test
    @DisplayName("updating changes the title of the stored article")
    void updateChangesTheTitle() {
        Article existing = new Article("Old title", "The original body of the article.", category, "zhihan");
        when(articleRepository.findById(7L)).thenReturn(Optional.of(existing));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(category));

        ArticleForm form = form("A better title", "The revised body of the article.", 1L);
        Article updated = articleService.update(7L, form);

        assertEquals("A better title", updated.getTitle());
    }

    @Test
    @DisplayName("deleting removes the article that was found")
    void deleteRemovesTheArticle() {
        Article existing = new Article("Delete me", "This article is about to be removed.", category, "zhihan");
        when(articleRepository.findById(3L)).thenReturn(Optional.of(existing));

        articleService.delete(3L);

        verify(articleRepository).delete(existing);
    }

    @Test
    @DisplayName("an unknown article id raises the not-found error")
    void unknownIdRaisesNotFound() {
        when(articleRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> articleService.getById(99L));
    }

    /** Build a form with the three fields the service reads. */
    private ArticleForm form(String title, String content, Long categoryId) {
        ArticleForm form = new ArticleForm();
        form.setTitle(title);
        form.setContent(content);
        form.setCategoryId(categoryId);
        return form;
    }
}