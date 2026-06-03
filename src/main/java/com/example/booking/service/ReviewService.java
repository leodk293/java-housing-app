package com.example.booking.service;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.model.Review;
import com.example.booking.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final AccommodationService accommodationService;
    private final BookingService bookingService;

    public ReviewService(ReviewRepository reviewRepository, AccommodationService accommodationService, BookingService bookingService) {
        this.reviewRepository = reviewRepository;
        this.accommodationService = accommodationService;
        this.bookingService = bookingService;
    }

    public List<Review> findAll() {
        return reviewRepository.findAll();
    }

    public List<Review> findForAccommodation(Accommodation accommodation) {
        return reviewRepository.findByAccommodationOrderByCreatedAtDesc(accommodation);
    }

    public List<Review> findByTenant(AppUser tenant) {
        return reviewRepository.findByTenantOrderByCreatedAtDesc(tenant);
    }

    @Transactional
    public Review leaveReview(Long accommodationId, AppUser tenant, int rating, String comment) {
        Accommodation accommodation = accommodationService.findById(accommodationId);
        if (!bookingService.tenantHasBooked(tenant, accommodation)) {
            throw new IllegalArgumentException("You can review only accommodations you have booked.");
        }

        Review review = new Review();
        review.setAccommodation(accommodation);
        review.setTenant(tenant);
        review.setRating(rating);
        review.setComment(comment);
        return reviewRepository.save(review);
    }

    @Transactional
    public void delete(Long reviewId) {
        reviewRepository.deleteById(reviewId);
    }

    @Transactional
    public void deleteByTenant(AppUser tenant) {
        reviewRepository.deleteByTenant(tenant);
    }
}
