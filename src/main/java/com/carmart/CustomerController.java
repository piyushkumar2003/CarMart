package com.carmart;

import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/customer")
public class CustomerController {

    private final CarService carService;
    private final UserService userService;
    private static final String CUSTOMER_SESSION = "customerLoggedIn";

    public CustomerController(CarService carService, UserService userService) {
        this.carService = carService;
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLogin() {
        return "customer-login";
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String username, @RequestParam String password, HttpSession session) {
        // assume AuthController already validated; here we just set session for compatibility
        session.setAttribute(CUSTOMER_SESSION, username);
        return "redirect:/customer/home";
    }

    @GetMapping("/home")
    public String customerHome(HttpSession session, Model model) {
        if (session.getAttribute(CUSTOMER_SESSION) == null) {
            return "redirect:/login"; // or /customer/login depending on your AuthController
        }
        model.addAttribute("username", session.getAttribute(CUSTOMER_SESSION));
        return "customer-home";
    }

    // PRICE search
    @GetMapping("/search/price")
    public String showPriceSelection(HttpSession session) {
        if (session.getAttribute(CUSTOMER_SESSION) == null) {
            return "redirect:/login";
        }
        return "select-price";
    }

    // BOOK selected car (works for both brand & price flows)
    @PostMapping("/book")
    public String bookCar(@RequestParam("selectedCarId") Long carId, Model model, HttpSession session) {
        if (session.getAttribute(CUSTOMER_SESSION) == null) {
            return "redirect:/login";
        }

        String username = session.getAttribute(CUSTOMER_SESSION).toString();

        // get display name if you store it
        Optional<User> userOpt = userService.findByUsername(username);
        String displayName = userOpt.map(User::getName).orElse(username);

        Optional<Car> opt = carService.getCarById(carId);
        if (opt.isPresent()) {
            Car car = opt.get();
            model.addAttribute("name", displayName);
            model.addAttribute("brand", car.getBrand());
            model.addAttribute("modelName", car.getModel());

            // If desired, mark car as booked in CarService or CarRepository here.

            return "success"; // success.html
        } else {
            model.addAttribute("error", "Selected car not found.");
            return "car-list";
        }
    }
    
    @GetMapping("/search/brand")
    public String showBrandSelection(HttpSession session, Model model) {
        if (session.getAttribute(CUSTOMER_SESSION) == null) {
            return "redirect:/customer/login";
        }
        // ✅ Fetch brands dynamically
        List<String> brands = carService.getAllBrands();
        model.addAttribute("brands", brands);
        return "select-brand";
    }

    @PostMapping("/search/brand")
    public String findModelsByBrand(@RequestParam("brand") String brand, Model model, HttpSession session) {
        if (session.getAttribute(CUSTOMER_SESSION) == null) {
            return "redirect:/customer/login";
        }
        // ✅ Fetch cars dynamically
        List<Car> cars = carService.getCarsByBrand(brand);
        model.addAttribute("cars", cars);
        return "car-list";
    }

    @PostMapping("/search/price")
    public String findModelsByPrice(@RequestParam("range") String range, Model model, HttpSession session) {
        if (session.getAttribute(CUSTOMER_SESSION) == null) {
            return "redirect:/customer/login";
        }
        boolean lessThanFive = "less".equals(range);
        // ✅ Fetch cars dynamically
        List<Car> cars = carService.getCarsByPriceRange(lessThanFive);
        model.addAttribute("cars", cars);
        return "car-list";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/";
    }
}
