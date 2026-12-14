package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.service.ArticleService;
import au.edu.mp.wikicms.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * The admin dashboard: a short summary of what is in the wiki plus links to the
 * two management screens.
 */
@Controller
@RequestMapping("/admin")
public class AdminHomeController {

    private final ArticleService articleService;
    private final CategoryService categoryService;

    public AdminHomeController(ArticleService articleService, CategoryService categoryService) {
        this.articleService = articleService;
        this.categoryService = categoryService;
    }

    @GetMapping
    public String dashboard(Model model) {
        model.addAttribute("pageTitle", "Admin Console");
        model.addAttribute("articleCount", articleService.listAll().size());
        model.addAttribute("categoryCount", categoryService.listAll().size());
        model.addAttribute("recentArticles", articleService.listRecent(5));
        return "admin/dashboard";
    }
}