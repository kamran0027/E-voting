package com.eci.evoting.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AuthController {

    @GetMapping("/")
    public String home() {
        return "redirect:/login";
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String error,
                            @RequestParam(required = false) String logout,
                            @RequestParam(required = false) String expired,
                            Model model) {
        if (error != null) model.addAttribute("errorMsg", "Invalid User ID or Password.");
        if (logout != null) model.addAttribute("logoutMsg", "You have been logged out successfully.");
        if (expired != null) model.addAttribute("errorMsg", "Your session has expired. Please login again.");
        return "auth/login";
    }
}
