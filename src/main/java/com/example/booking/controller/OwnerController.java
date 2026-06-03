package com.example.booking.controller;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.service.AccommodationService;
import com.example.booking.service.BookingService;
import com.example.booking.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;

@Controller
@RequestMapping("/owner")
public class OwnerController {

    private final UserService userService;
    private final AccommodationService accommodationService;
    private final BookingService bookingService;

    public OwnerController(UserService userService, AccommodationService accommodationService, BookingService bookingService) {
        this.userService = userService;
        this.accommodationService = accommodationService;
        this.bookingService = bookingService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        AppUser owner = userService.findByEmail(principal.getName());
        model.addAttribute("owner", owner);
        model.addAttribute("accommodations", accommodationService.findByOwner(owner));
        model.addAttribute("bookings", bookingService.getOwnerBookings(owner));
        return "owner/dashboard";
    }

    @GetMapping("/accommodations/new")
    public String newAccommodation(Model model) {
        model.addAttribute("accommodation", new Accommodation());
        return "owner/form";
    }

    @PostMapping("/accommodations")
    public String createAccommodation(
            @Valid @ModelAttribute Accommodation accommodation,
            BindingResult bindingResult,
            @RequestParam MultipartFile picture,
            Principal principal
    ) {
        if (bindingResult.hasErrors()) {
            return "owner/form";
        }
        AppUser owner = userService.findByEmail(principal.getName());
        accommodationService.save(accommodation, owner, picture);
        return "redirect:/owner/dashboard";
    }

    @GetMapping("/accommodations/{id}/edit")
    public String editAccommodation(@PathVariable Long id, Model model, Principal principal) {
        AppUser owner = userService.findByEmail(principal.getName());
        model.addAttribute("accommodation", accommodationService.findOwnedBy(id, owner));
        return "owner/form";
    }

    @PostMapping("/accommodations/{id}")
    public String updateAccommodation(
            @PathVariable Long id,
            @Valid @ModelAttribute Accommodation accommodation,
            BindingResult bindingResult,
            @RequestParam MultipartFile picture,
            Principal principal
    ) {
        if (bindingResult.hasErrors()) {
            accommodation.setId(id);
            return "owner/form";
        }
        AppUser owner = userService.findByEmail(principal.getName());
        accommodationService.update(id, accommodation, owner, picture);
        return "redirect:/owner/dashboard";
    }

    @PostMapping("/accommodations/{id}/delete")
    public String deleteAccommodation(@PathVariable Long id, Principal principal) {
        AppUser owner = userService.findByEmail(principal.getName());
        accommodationService.findOwnedBy(id, owner);
        accommodationService.delete(id);
        return "redirect:/owner/dashboard";
    }
}
