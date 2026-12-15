package au.edu.mp.wikicms.config;

import au.edu.mp.wikicms.controller.UserController;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds the signed-in names to the model of every page, so the navigation bar
 * can show who is signed in without every controller copying the session value.
 */
@ControllerAdvice
public class GlobalModelAdvice {

    /** @return the admin's display name, or null when nobody is signed in */
    @ModelAttribute("currentAdminName")
    public String currentAdminName(HttpSession session) {
        Object name = session.getAttribute(AdminAuthInterceptor.SESSION_DISPLAY_NAME);
        return name == null ? null : name.toString();
    }

    /** @return the reader's display name, or null when nobody is signed in */
    @ModelAttribute("currentUserName")
    public String currentUserName(HttpSession session) {
        Object name = session.getAttribute(UserController.SESSION_USER_NAME);
        return name == null ? null : name.toString();
    }
}