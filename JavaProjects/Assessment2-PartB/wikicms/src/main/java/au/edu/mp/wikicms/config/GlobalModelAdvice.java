package au.edu.mp.wikicms.config;

import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds the signed-in admin's name to the model of every page.
 *
 * <p>Without this each controller would have to copy the session value into its
 * own model just so the navigation bar can show "Logout". The advice runs once
 * per request and keeps the templates free of session lookups.</p>
 */
@ControllerAdvice
public class GlobalModelAdvice {

    /**
     * @return the admin's display name, or null when nobody is signed in
     */
    @ModelAttribute("currentAdminName")
    public String currentAdminName(HttpSession session) {
        Object name = session.getAttribute(AdminAuthInterceptor.SESSION_DISPLAY_NAME);
        return name == null ? null : name.toString();
    }
}