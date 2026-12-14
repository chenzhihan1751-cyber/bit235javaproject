package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.model.Article;
import au.edu.mp.wikicms.service.ArticleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Public, read-only article pages. No login is needed here: the assignment says
 * a visitor who is not signed in may still read articles.
 */
@Controller
@RequestMapping("/articles")
public class ArticleController {

    private final ArticleService articleService;

    public ArticleController(ArticleService articleService) {
        this.articleService = articleService;
    }

    /** The full list of articles, newest first. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("pageTitle", "Articles");
        model.addAttribute("articles", articleService.listAll());
        return "articles";
    }

    /** One article, with its category shown as a link. */
    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Article article = articleService.getById(id);
        model.addAttribute("pageTitle", article.getTitle());
        model.addAttribute("article", article);
        return "article";
    }
}