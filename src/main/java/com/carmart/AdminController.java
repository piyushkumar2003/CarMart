package com.carmart;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final CarService carService;
    private static final String ADMIN_SESSION = "adminLoggedIn";
    // credentials from screenshots
    private static final String ADMIN_USER = "stella@gmail.com";
    private static final String ADMIN_PASS = "admin";

    public AdminController(CarService carService) {
        this.carService = carService;
    }

    @GetMapping("/login")
    public String showLogin() {
        return "admin-login"; // templates/admin-login.html
    }

    @PostMapping("/login")
    public String processLogin(@RequestParam String userId,
                               @RequestParam String password,
                               HttpSession session,
                               Model model) {
        if (ADMIN_USER.equalsIgnoreCase(userId) && ADMIN_PASS.equals(password)) {
            session.setAttribute(ADMIN_SESSION, userId);
            return "redirect:/admin/home";
        } else {
            model.addAttribute("error", "Please check your credentials");
            return "admin-login";
        }
    }

    @GetMapping("/home")
    public String adminHome(HttpSession session) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }
        return "admin-home"; // templates/admin-home.html
    }

    // Add Car flow (unchanged)
    @GetMapping("/car/add")
    public String addCarForm(Model model, HttpSession session) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("car", new Car());
        return "add-car"; // templates/add-car.html
    }

    @PostMapping("/car/add")
    public String processAddCar(@Valid @ModelAttribute("car") Car car,
                                BindingResult bindingResult,
                                HttpSession session,
                                Model model) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }

        if (bindingResult.hasErrors()) {
            return "add-car";
        }

        carService.saveCar(car);
        model.addAttribute("msg", "Car added successfully");
        return "car-added"; // templates/car-added.html
    }

    
 // Show all cars for modification
    @GetMapping("/car/modify")
    public String showCarList(HttpSession session, Model model) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }
        model.addAttribute("cars", carService.getAllCars());
        return "modify-car-list"; // templates/modify-car-list.html
    }

    // Show edit form for selected car
    @GetMapping("/car/edit/{id}")
    public String editCarForm(@PathVariable("id") Long id,
                              HttpSession session,
                              Model model) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }
        Car car = carService.getCarById(id).orElseThrow(() -> new IllegalArgumentException("Invalid car Id:" + id));
        model.addAttribute("car", car);
        return "edit-car"; // templates/edit-car.html
    }

    // Process update
    @PostMapping("/car/update/{id}")
    public String updateCar(@PathVariable("id") Long id,
                            @Valid @ModelAttribute("car") Car car,
                            BindingResult result,
                            HttpSession session,
                            Model model) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }

        if (result.hasErrors()) {
            return "edit-car";
        }

        car.setId(id); 
        carService.saveCar(car); // this will update, not insert

        model.addAttribute("msg", "Car updated successfully!");
        return "car-updated";
    }
 // Delete Car
    @PostMapping("/car/delete/{id}")
    public String deleteCar(@PathVariable("id") Long id,
                            HttpSession session,
                            Model model) {
        if (session.getAttribute(ADMIN_SESSION) == null) {
            return "redirect:/admin/login";
        }

        carService.deleteCar(id);
        model.addAttribute("msg", "Car deleted successfully!");
        return "car-deleted"; // create templates/car-deleted.html
    }


    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.removeAttribute(ADMIN_SESSION);
        return "redirect:/";
    }
}
