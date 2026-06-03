package com.example.booking.repository;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.model.Booking;
import com.example.booking.model.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByTenantAndStatusOrderByCreatedAtDesc(AppUser tenant, BookingStatus status);

    List<Booking> findByTenantOrderByCreatedAtDesc(AppUser tenant);

    List<Booking> findByAccommodationOwnerAndStatusOrderByCreatedAtDesc(AppUser owner, BookingStatus status);

    boolean existsByTenantAndAccommodationAndStatus(AppUser tenant, Accommodation accommodation, BookingStatus status);

    boolean existsByTenantAndAccommodationAndStatusIn(AppUser tenant, Accommodation accommodation, List<BookingStatus> statuses);

    void deleteByAccommodation(Accommodation accommodation);

    void deleteByTenant(AppUser tenant);
}
