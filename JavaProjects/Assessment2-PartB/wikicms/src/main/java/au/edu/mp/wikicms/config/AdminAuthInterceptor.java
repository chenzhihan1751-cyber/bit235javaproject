package au.edu.mp.wikicms.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Guards every page under /admin.
 *
 * <p>Spring MVC runs this before the controller method. If the session does not
 * hold a signed-in admin the request is redirected to the login page, so an
 * admin URL cannot be opened just by typing it into the address bar.</p>
 *
 * <p>The session id travels in the JSESSIONID cookie. The browser sends it with
 * every request, which is how the server recognises the same admin across many
 * page loads - HTTP itself remembers nothing between requests.</p>
 */
@Component
public class AdminAuthInterceptor implements HandlerInterceptor {

    /** Session attribute that marks a signed-in admin. */
    public static final String SESSION_ADMIN = "signedInAdmin";

    /** Session attribute holding the friendly name shown in the navigation bar. */
    public static final String SESSION_DISPLAY_NAME = "signedInAdminName";

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        HttpSession session = request.getSession(false);
        boolean signedIn = session != null && session.getAttribute(SESSION_ADMIN) != null;
        if (signedIn) {
            return true;
        }

        // Not signed in: send the browser to the login page and stop this request.
        response.sendRedirect(request.getContextPath() + "/admin/login?required");
        return false;
    }
}