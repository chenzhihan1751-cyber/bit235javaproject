package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Public home page: a preview of the most recent articles.
 */
@Controller
public class HomeController {

    /** How many article cards the home page shows (one row of three). */
    private static final int RECENT_ARTICLE_LIMIT = 3;

    private final ArticleService articleService;

    public HomeController(ArticleService articleService) {
        this.articleService = articleService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("pageTitle", "Home");
        model.addAttribute("articles", articleService.listRecent(RECENT_ARTICLE_LIMIT));
        return "home";
    }
}