package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.model.Category;
import au.edu.mp.wikicms.model.CategoryCard;
import au.edu.mp.wikicms.service.ArticleService;
import au.edu.mp.wikicms.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * Public category pages: the list of categories and the articles inside one
 * category.
 */
@Controller
@RequestMapping("/categories")
public class CategoryController {

    private final CategoryService categoryService;
    private final ArticleService articleService;

    public CategoryController(CategoryService categoryService, ArticleService articleService) {
        this.categoryService = categoryService;
        this.articleService = articleService;
    }

    /** All categories as cards, each with its article count. */
    @GetMapping
    public String list(Model model) {
        List<CategoryCard> cards = categoryService.listAll().stream()
                .map(category -> new CategoryCard(category.getId(), category.getName(),
                        category.getDescription(), articleService.countByCategory(category.getId())))
                .toList();
        model.addAttribute("pageTitle", "Categories");
        model.addAttribute("categories", cards);
        return "categories";
    }

    /** One category and the articles that belong to it. */
    @GetMapping("/{id}")
    public String single(@PathVariable Long id, Model model) {
        Category category = categoryService.getById(id);
        model.addAttribute("pageTitle", category.getName());
        model.addAttribute("category", category);
        model.addAttribute("articles", articleService.listByCategory(id));
        return "category";
    }
}