package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.config.AdminAuthInterceptor;
import au.edu.mp.wikicms.model.Article;
import au.edu.mp.wikicms.model.ArticleForm;
import au.edu.mp.wikicms.service.ArticleService;
import au.edu.mp.wikicms.service.CategoryService;
import au.edu.mp.wikicms.service.FormValidationException;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * The admin console screens that manage articles: list, create, edit, delete.
 *
 * <p>Every method here is reached through AdminAuthInterceptor first, so by the
 * time a method runs the session is known to hold a signed-in admin.</p>
 *
 * <p>Create and update follow the POST-Redirect-GET pattern: the POST finishes
 * with a redirect, so pressing F5 on the list page repeats the GET and not the
 * insert.</p>
 */
@Controller
@RequestMapping("/admin/articles")
public class AdminArticleController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminArticleController(ArticleService articleService,
                                 CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    /** The table of every article with Edit and Delete actions. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Manage Articles");
        model.addAttribute("articles", articleService.listAll());
        return "admin/articles";
    }

    /** Empty form for a new article. */
    @GetMapping("/new")
    public String createForm(Model model) {
        return showForm(new ArticleForm(), model, "create");
    }

    /** Save a new article, then go back to the list. */
    @PostMapping
    public String create(@ModelAttribute("form") ArticleForm form,
                         HttpSession session,
                         Model model) {
        String author = String.valueOf(session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN));
        try {
            articleService.create(form, author);
            return "redirect:/admin/articles?created";
        } catch (FormValidationException ex) {
            return showFormWithErrors(form, model, "create", ex);
        }
    }

    /** Form filled with the values already stored. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Article article = articleService.getById(id);
        ArticleForm form = new ArticleForm();
        form.setId(article.getId());
        form.setTitle(article.getTitle());
        form.setContent(article.getContent());
        form.setCategoryId(article.getCategory().getId());
        return showForm(form, model, "edit");
    }

    /** Apply the edited values. */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @ModelAttribute("form") ArticleForm form,
                         Model model) {
        try {
            articleService.update(id, form);
            return "redirect:/admin/articles?updated";
        } catch (FormValidationException ex) {
            form.setId(id);
            return showFormWithErrors(form, model, "edit", ex);
        }
    }

    /** Confirmation page: shows the article that is about to be removed. */
    @GetMapping("/{id}/delete")
    public String deleteConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("pageTitle", "Delete Article");
        model.addAttribute("article", articleService.getById(id));
        return "admin/article-delete";
    }

    /** Actually remove the article after the admin confirmed. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        articleService.delete(id);
        return "redirect:/admin/articles?deleted";
    }

    /** Shared setup for the create and edit screens. */
    private String showForm(ArticleForm form, Model model, String mode) {
        model.addAttribute("form", form);
        model.addAttribute("categories", categoryService.listAll());
        model.addAttribute("mode", mode);
        model.addAttribute("pageTitle", "create".equals(mode) ? "New Article" : "Edit Article");
        return "admin/article-form";
    }

    /** Same as showForm, plus the per-field messages from the service. */
    private String showFormWithErrors(ArticleForm form, Model model, String mode,
                                      FormValidationException ex) {
        model.addAttribute("fieldErrors", ex.getFieldErrors());
        model.addAttribute("errorMessage", "Please check the highlighted fields and try again.");
        return showForm(form, model, mode);
    }
}