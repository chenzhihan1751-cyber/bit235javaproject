package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.service.NotFoundException;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

/**
 * Turns a missing record into the friendly "not found" page instead of a stack
 * trace, and returns a real 404 status so a search engine or a link checker can
 * see that the page does not exist.
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public String handleNotFound(NotFoundException ex, Model model, HttpServletResponse response) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        model.addAttribute("pageTitle", "Not found");
        model.addAttribute("message", ex.getMessage());
        return "error/not-found";
    }
}