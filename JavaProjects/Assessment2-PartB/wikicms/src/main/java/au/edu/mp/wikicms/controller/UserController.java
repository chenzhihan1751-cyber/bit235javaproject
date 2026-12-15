package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.model.RegisterForm;
import au.edu.mp.wikicms.model.User;
import au.edu.mp.wikicms.service.FormValidationException;
import au.edu.mp.wikicms.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

/**
 * Reader pages: register, login, welcome and logout.
 *
 * <p>Readers have their own session attributes so that a reader being signed in
 * does not grant access to the admin console.</p>
 */
@Controller
public class UserController {

    /** Session attribute holding the signed-in reader's username. */
    public static final String SESSION_USER = "signedInUser";

    /** Session attribute holding the reader's display name. */
    public static final String SESSION_USER_NAME = "signedInUserName";

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** The user login form. */
    @GetMapping("/login")
    public String loginForm(@RequestParam(value = "registered", required = false) String registered,
                            @RequestParam(value = "required", required = false) String required,
                            HttpSession session,
                            Model model) {
        if (session.getAttribute(SESSION_USER) != null) {
            return "redirect:/welcome";
        }
        if (registered != null) {
            model.addAttribute("infoMessage", "Account created. Please sign in.");
        }
        if (required != null) {
            model.addAttribute("infoMessage", "Please sign in before opening your welcome page.");
        }
        model.addAttribute("pageTitle", "User Login");
        return "user-login";
    }

    /** Check the reader's username and password. */
    @PostMapping("/login")
    public String login(@RequestParam String username,
                        @RequestParam String password,
                        HttpSession session,
                        Model model) {
        Optional<User> account = userService.authenticate(username, password);
        if (account.isEmpty()) {
            model.addAttribute("errorMessage", "Invalid username or password.");
            model.addAttribute("username", username);
            model.addAttribute("pageTitle", "User Login");
            return "user-login";
        }

        User user = account.get();
        session.setAttribute(SESSION_USER, user.getUsername());
        session.setAttribute(SESSION_USER_NAME, user.getDisplayName());
        return "redirect:/welcome";
    }

    /** The welcome page a signed-in reader sees. */
    @GetMapping("/welcome")
    public String welcome(HttpSession session, Model model) {
        Object username = session.getAttribute(SESSION_USER);
        if (username == null) {
            return "redirect:/login?required";
        }
        model.addAttribute("pageTitle", "Welcome");
        model.addAttribute("username", username);
        model.addAttribute("displayName", session.getAttribute(SESSION_USER_NAME));
        return "welcome";
    }

    /** The registration form. */
    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("form", new RegisterForm());
        model.addAttribute("pageTitle", "Register");
        return "register";
    }

    /** Create the reader account and send them to the login page. */
    @PostMapping("/register")
    public String register(@ModelAttribute("form") RegisterForm form, Model model) {
        try {
            userService.register(form);
            return "redirect:/login?registered";
        } catch (FormValidationException ex) {
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("errorMessage", "Please check the highlighted fields and try again.");
            model.addAttribute("pageTitle", "Register");
            return "register";
        }
    }

    /** Reader logout: the whole session is dropped. */
    @PostMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/?signedOut";
    }
}