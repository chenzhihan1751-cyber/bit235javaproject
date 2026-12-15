package au.edu.mp.wikicms.controller;

import au.edu.mp.wikicms.config.AdminAuthInterceptor;
import au.edu.mp.wikicms.model.AdminForm;
import au.edu.mp.wikicms.service.AdminService;
import au.edu.mp.wikicms.service.FormValidationException;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin account management: list, add and delete admin accounts.
 */
@Controller
@RequestMapping("/admin/accounts")
public class AdminAccountController {

    private final AdminService adminService;

    public AdminAccountController(AdminService adminService) {
        this.adminService = adminService;
    }

    /** Table of admin accounts. */
    @GetMapping
    public String list(Model model, HttpSession session) {
        model.addAttribute("pageTitle", "Manage Accounts");
        model.addAttribute("admins", adminService.listAll());
        model.addAttribute("signedInUsername", session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN));
        return "admin/accounts";
    }

    /** Form for adding a new admin account. */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("form", new AdminForm());
        model.addAttribute("pageTitle", "Add Admin Account");
        return "admin/account-new";
    }

    /** Save the new admin account. */
    @PostMapping
    public String create(@ModelAttribute("form") AdminForm form, Model model) {
        try {
            adminService.createAdmin(form.getUsername(), form.getPassword(), form.getDisplayName());
            return "redirect:/admin/accounts?created";
        } catch (FormValidationException ex) {
            model.addAttribute("fieldErrors", ex.getFieldErrors());
            model.addAttribute("errorMessage", "Please check the highlighted fields and try again.");
            model.addAttribute("pageTitle", "Add Admin Account");
            return "admin/account-new";
        }
    }

    /** Confirmation page before deleting an account. */
    @GetMapping("/{id}/delete")
    public String deleteConfirm(@PathVariable Long id, Model model) {
        model.addAttribute("pageTitle", "Delete Admin Account");
        model.addAttribute("admin", adminService.getById(id));
        return "admin/account-delete";
    }

    /** Delete the account, unless it is the one signed in or the last one. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, HttpSession session, Model model) {
        String signedIn = String.valueOf(session.getAttribute(AdminAuthInterceptor.SESSION_ADMIN));
        try {
            adminService.deleteAccount(id, signedIn);
            return "redirect:/admin/accounts?deleted";
        } catch (FormValidationException ex) {
            model.addAttribute("pageTitle", "Manage Accounts");
            model.addAttribute("admins", adminService.listAll());
            model.addAttribute("signedInUsername", signedIn);
            model.addAttribute("errorMessage",
                    ex.getFieldErrors().values().stream().findFirst()
                            .orElse("That account could not be deleted."));
            return "admin/accounts";
        }
    }
}