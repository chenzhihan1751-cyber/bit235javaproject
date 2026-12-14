package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.model.CategoryCard;
import au.edu.mp.wikicms.model.CategoryForm;
import au.edu.mp.wikicms.service.ArticleService;
import au.edu.mp.wikicms.service.CategoryService;
import au.edu.mp.wikicms.service.FormValidationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Admin screen for categories: the list plus a form that creates a new one.
 *
 * <p>Article CRUD is the workflow required in full by the brief; categories are
 * supported with create and list so that a new article always has somewhere to
 * live.</p>
 */
@Controller
@RequestMapping("/admin/categories")
public class AdminCategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public AdminCategoryController(CategoryService categoryService,
                                   ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    /** List of categories with the create form beside it. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Manage Categories");
        model.addAttribute("form", new CategoryForm());
        model.addAttribute("categories", categoryCards());
        return "admin/categories";
    }

    /** Create a category and return to the same screen with a message. */
    @PostMapping
    public String create(@ModelAttribute("form") CategoryForm form, Model model) {
        try {
            categoryService.create(form);
            return "redirect:/admin/categories?created";
        } catch (FormValidationException ex) {
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("errorMessage", "Please check the highlighted fields and try again.");
            model.addAttribute("pageTitle", "Manage Categories");
            model.addAttribute("categories", categoryCards());
            return "admin/categories";
        }
    }

    /** Build the cards once, for both the GET and the failed POST. */
    private List<CategoryCard> categoryCards() {
        return categoryService.listAll().stream()
                .map(category -> new CategoryCard(category.getId(), category.getName(),
                        category.getDescription(), articleService.countByCategory(category.getId())))
                .toList();
    }
}