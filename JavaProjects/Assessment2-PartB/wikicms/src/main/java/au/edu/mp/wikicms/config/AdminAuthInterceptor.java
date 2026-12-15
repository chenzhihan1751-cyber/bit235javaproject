package au.edu.mp.wikicms.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Blocks /admin unless the session says somebody signed in.
 *
 * <p>Runs before the controller, so an admin URL typed straight into the address
 * bar never reaches a controller method. The browser sends the JSESSIONID
 * cookie with every request, which is how the server knows it is the same admin
 * on the next page.</p>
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