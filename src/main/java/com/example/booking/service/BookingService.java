package com.example.booking.service;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.model.Booking;
import com.example.booking.model.BookingStatus;
import com.example.booking.repository.BookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final AccommodationService accommodationService;

    public BookingService(BookingRepository bookingRepository, AccommodationService accommodationService) {
        this.bookingRepository = bookingRepository;
        this.accommodationService = accommodationService;
    }

    @Transactional
    public void addToCart(Long accommodationId, AppUser tenant) {
        Accommodation accommodation = accommodationService.findById(accommodationId);
        boolean alreadyInCart = bookingRepository.existsByTenantAndAccommodationAndStatus(tenant, accommodation, BookingStatus.CART);
        if (alreadyInCart) {
            return;
        }

        Booking booking = new Booking();
        booking.setTenant(tenant);
        booking.setAccommodation(accommodation);
        booking.setStatus(BookingStatus.CART);
        bookingRepository.save(booking);
    }

    public List<Booking> getCart(AppUser tenant) {
        return bookingRepository.findByTenantAndStatusOrderByCreatedAtDesc(tenant, BookingStatus.CART);
    }

    public List<Booking> getConfirmedBookings(AppUser tenant) {
        return bookingRepository.findByTenantAndStatusOrderByCreatedAtDesc(tenant, BookingStatus.CONFIRMED);
    }

    public List<Booking> getOwnerBookings(AppUser owner) {
        return bookingRepository.findByAccommodationOwnerAndStatusOrderByCreatedAtDesc(owner, BookingStatus.CONFIRMED);
    }

    @Transactional
    public void confirmCart(AppUser tenant) {
        List<Booking> cart = getCart(tenant);
        for (Booking booking : cart) {
            booking.setStatus(BookingStatus.CONFIRMED);
            booking.setConfirmedAt(LocalDateTime.now());
        }
        bookingRepository.saveAll(cart);
    }

    @Transactional
    public void removeFromCart(Long bookingId, AppUser tenant) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (booking.getTenant().getId().equals(tenant.getId()) && booking.getStatus() == BookingStatus.CART) {
            bookingRepository.delete(booking);
        }
    }

    public boolean tenantHasBooked(AppUser tenant, Accommodation accommodation) {
        return bookingRepository.existsByTenantAndAccommodationAndStatusIn(
                tenant,
                accommodation,
                List.of(BookingStatus.CONFIRMED)
        );
    }

    @Transactional
    public void deleteByTenant(AppUser tenant) {
        bookingRepository.deleteByTenant(tenant);
    }
}
