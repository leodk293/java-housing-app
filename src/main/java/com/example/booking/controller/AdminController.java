package com.example.booking.controller;

import com.example.booking.model.AppUser;
import com.example.booking.service.AccommodationService;
import com.example.booking.service.BookingService;
import com.example.booking.service.ReviewService;
import com.example.booking.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;
    private final AccommodationService accommodationService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public AdminController(
            UserService userService,
            AccommodationService accommodationService,
            BookingService bookingService,
            ReviewService reviewService
    ) {
        this.userService = userService;
        this.accommodationService = accommodationService;
        this.bookingService = bookingService;
        this.reviewService = reviewService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("owners", userService.findOwners());
        model.addAttribute("accommodations", accommodationService.findAll());
        model.addAttribute("reviews", reviewService.findAll());
        return "admin/dashboard";
    }

    @PostMapping("/owners/{id}/delete")
    @Transactional
    public String deleteOwner(@PathVariable Long id) {
        AppUser owner = userService.findById(id);
        accommodationService.deleteAllByOwner(owner);
        bookingService.deleteByTenant(owner);
        reviewService.deleteByTenant(owner);
        userService.delete(owner);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/accommodations/{id}/delete")
    public String deleteAccommodation(@PathVariable Long id) {
        accommodationService.delete(id);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/reviews/{id}/delete")
    public String deleteReview(@PathVariable Long id) {
        reviewService.delete(id);
        return "redirect:/admin/dashboard";
    }
}
