package com.example.booking.controller;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.service.AccommodationService;
import com.example.booking.service.BookingService;
import com.example.booking.service.ReviewService;
import com.example.booking.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.security.Principal;

@Controller
@RequestMapping("/tenant")
public class TenantController {

    private final UserService userService;
    private final AccommodationService accommodationService;
    private final BookingService bookingService;
    private final ReviewService reviewService;

    public TenantController(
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

    @GetMapping("/search")
    public String search(@RequestParam(required = false) String name, Model model) {
        model.addAttribute("name", name);
        model.addAttribute("accommodations", accommodationService.search(name));
        return "tenant/search";
    }

    @PostMapping("/cart/add/{accommodationId}")
    public String addToCart(@PathVariable Long accommodationId, Principal principal) {
        AppUser tenant = userService.findByEmail(principal.getName());
        bookingService.addToCart(accommodationId, tenant);
        return "redirect:/tenant/cart";
    }

    @GetMapping("/cart")
    public String cart(Model model, Principal principal) {
        AppUser tenant = userService.findByEmail(principal.getName());
        model.addAttribute("cart", bookingService.getCart(tenant));
        return "tenant/cart";
    }

    @PostMapping("/cart/remove/{bookingId}")
    public String removeFromCart(@PathVariable Long bookingId, Principal principal) {
        AppUser tenant = userService.findByEmail(principal.getName());
        bookingService.removeFromCart(bookingId, tenant);
        return "redirect:/tenant/cart";
    }

    @PostMapping("/cart/confirm")
    public String confirmCart(Principal principal) {
        AppUser tenant = userService.findByEmail(principal.getName());
        bookingService.confirmCart(tenant);
        return "redirect:/tenant/bookings?confirmed";
    }

    @GetMapping("/bookings")
    public String bookings(Model model, Principal principal) {
        AppUser tenant = userService.findByEmail(principal.getName());
        model.addAttribute("bookings", bookingService.getConfirmedBookings(tenant));
        model.addAttribute("reviews", reviewService.findByTenant(tenant));
        return "tenant/bookings";
    }

    @GetMapping("/reviews/new/{accommodationId}")
    public String newReview(@PathVariable Long accommodationId, Model model, Principal principal) {
        AppUser tenant = userService.findByEmail(principal.getName());
        Accommodation accommodation = accommodationService.findById(accommodationId);
        if (!bookingService.tenantHasBooked(tenant, accommodation)) {
            return "redirect:/tenant/bookings?reviewDenied";
        }
        model.addAttribute("accommodation", accommodation);
        return "tenant/review-form";
    }

    @PostMapping("/reviews/{accommodationId}")
    public String createReview(
            @PathVariable Long accommodationId,
            @RequestParam int rating,
            @RequestParam String comment,
            Principal principal
    ) {
        AppUser tenant = userService.findByEmail(principal.getName());
        reviewService.leaveReview(accommodationId, tenant, rating, comment);
        return "redirect:/tenant/bookings?reviewed";
    }
}
