package com.example.booking.controller;

import com.example.booking.model.Accommodation;
import com.example.booking.service.AccommodationService;
import com.example.booking.service.ReviewService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class HomeController {

    private final AccommodationService accommodationService;
    private final ReviewService reviewService;

    public HomeController(AccommodationService accommodationService, ReviewService reviewService) {
        this.accommodationService = accommodationService;
        this.reviewService = reviewService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("accommodations", accommodationService.findAll());
        return "index";
    }

    @GetMapping("/accommodations/{id}")
    public String details(@PathVariable Long id, Model model) {
        Accommodation accommodation = accommodationService.findById(id);
        model.addAttribute("accommodation", accommodation);
        model.addAttribute("reviews", reviewService.findForAccommodation(accommodation));
        return "details";
    }
}
