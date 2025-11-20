package com.carmart;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
public class AuthController {

    private final UserService userService;
    private static final String ADMIN_USER = "stella@gmail.com";
    private static final String ADMIN_PASS = "admin";

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Registration form (GET)
    @GetMapping("/register")
    public String showRegistration(Model model) {
        model.addAttribute("user", new User());
        return "register";            // templates/register.html must exist
    }

    // Registration submit (POST)
    @PostMapping("/register")
    public String processRegistration(@Valid @ModelAttribute("user") User user,
                                      BindingResult result,
                                      Model model) {
        // validation errors (e.g. @NotBlank etc)
        if (result.hasErrors()) {
            return "register";
        }

        // check duplicates
        if (userService.existsByUsername(user.getUsername())) {
            model.addAttribute("error", "Username already exists. Choose another.");
            return "register";
        }
        if (userService.existsByEmail(user.getEmail())) {
            model.addAttribute("error", "Email already registered. Use another.");
            return "register";
        }

        try {
            userService.registerUser(user);
        } catch (DataIntegrityViolationException ex) {
            // In case unique constraint is violated at DB level
            model.addAttribute("error", "User could not be registered (duplicate data).");
            return "register";
        } catch (Exception ex) {
            model.addAttribute("error", "An unexpected error occurred. Please try again.");
            return "register";
        }


        return "redirect:/login";
    }

    // Login form (GET)
    @GetMapping("/login")
    public String showLogin(Model model) {
        return "customer-login";      // templates/customer-login.html must exist
    }

    // Login submit (POST)
    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        // Admin check (hardcoded)
        if (ADMIN_USER.equalsIgnoreCase(username) && ADMIN_PASS.equals(password)) {
            session.setAttribute("adminLoggedIn", true);
            return "redirect:/admin/home";
        }

        // Customer login: verify username/password from DB
        Optional<User> user = userService.validateLogin(username, password);
        if (user.isPresent()) {
            session.setAttribute("customerLoggedIn", user.get().getUsername());
            // redirect to customer home (controller should check session)
            return "redirect:/customer/home";
        } else {
            model.addAttribute("error", "Invalid username or password");
            return "customer-login";
        }
    }

    // Logout
    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
