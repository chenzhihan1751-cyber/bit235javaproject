package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.config.AdminAuthInterceptor;
import au.edu.mp.wikicms.model.Admin;
import au.edu.mp.wikicms.service.AdminService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Login and logout for the admin console.
 *
 * <p>The login page is the only page under /admin that the interceptor lets
 * through, otherwise nobody could ever sign in.</p>
 */
@Controller
@RequestMapping("/admin")
public class LoginController {

    private final AdminService adminService;

    public LoginController(AdminService adminService) {
        this.adminService = adminService;
    }

    /**
     * Show the login form.
     *
     * @param required present when the interceptor redirected the browser here
     *                 after an attempt to open an admin page without signing in
     */
    @GetMapping("/login")
    public String loginForm(@RequestParam(value = "required", required = false) String required,
                            HttpSession session,
                            Model model) {
        if (session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN) != null) {
            // Already signed in: no reason to show the form again.
            return "redirect:/admin/articles";
        }
        if (required != null) {
            model.addAttribute("infoMessage", "Please sign in before opening the admin console.");
        }
        model.addAttribute("pageTitle", "Admin Login");
        return "login";
    }

    /**
     * Check the submitted credentials.
     *
     * <p>On success the username and display name are stored in the session and
     * the browser is redirected (POST-Redirect-GET), so refreshing the page does
     * not resubmit the form.</p>
     */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {

        Optional<Admin> account = adminService.authenticate(username, password);
        if (account.isEmpty()) {
            model.addAttribute("errorMessage", "Invalid username or password.");
            model.addAttribute("username", username);
            model.addAttribute("pageTitle", "Admin Login");
            return "login";
        }

        Admin admin = account.get();
        session.setAttribute(AdminAuthInterceptor.SESSION_ADMIN, admin.getUsername());
        session.setAttribute(AdminAuthInterceptor.SESSION_DISPLAY_NAME, admin.getDisplayName());
        return "redirect:/admin/articles?signedIn";
    }

    /**
     * Sign out and throw the session away.
     *
     * <p>Logout is a POST rather than a link so that a stray image or a shared
     * URL cannot sign the admin out by accident.</p>
     */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/?signedOut";
    }
}