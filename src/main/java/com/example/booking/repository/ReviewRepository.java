package com.example.booking.repository;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    List<Review> findByAccommodationOrderByCreatedAtDesc(Accommodation accommodation);

    List<Review> findByTenantOrderByCreatedAtDesc(AppUser tenant);

    void deleteByAccommodation(Accommodation accommodation);

    void deleteByTenant(AppUser tenant);
}
