package com.example.booking.service;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.model.Role;
import com.example.booking.repository.AccommodationRepository;
import com.example.booking.repository.BookingRepository;
import com.example.booking.repository.ReviewRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class AccommodationService {

    private final AccommodationRepository accommodationRepository;
    private final BookingRepository bookingRepository;
    private final ReviewRepository reviewRepository;
    private final UploadService uploadService;

    public AccommodationService(
            AccommodationRepository accommodationRepository,
            BookingRepository bookingRepository,
            ReviewRepository reviewRepository,
            UploadService uploadService
    ) {
        this.accommodationRepository = accommodationRepository;
        this.bookingRepository = bookingRepository;
        this.reviewRepository = reviewRepository;
        this.uploadService = uploadService;
    }

    public List<Accommodation> findAll() {
        return accommodationRepository.findAll();
    }

    public List<Accommodation> search(String name) {
        if (name == null || name.isBlank()) {
            return accommodationRepository.findAll();
        }
        return accommodationRepository.findByNameContainingIgnoreCaseOrderByName(name.trim());
    }

    public List<Accommodation> findByOwner(AppUser owner) {
        return accommodationRepository.findByOwnerOrderByName(owner);
    }

    public Accommodation findById(Long id) {
        return accommodationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Accommodation not found"));
    }

    @Transactional
    public Accommodation save(Accommodation accommodation, AppUser owner, MultipartFile picture) {
        if (owner.getRole() != Role.OWNER) {
            throw new IllegalArgumentException("Only owners can manage accommodations.");
        }

        String picturePath = uploadService.store(picture);
        if (picturePath != null) {
            accommodation.setPicturePath(picturePath);
        }
        accommodation.setOwner(owner);
        return accommodationRepository.save(accommodation);
    }

    @Transactional
    public Accommodation update(Long id, Accommodation form, AppUser owner, MultipartFile picture) {
        Accommodation accommodation = findOwnedBy(id, owner);
        accommodation.setName(form.getName());
        accommodation.setPrice(form.getPrice());
        accommodation.setDescription(form.getDescription());
        accommodation.setAvailableFrom(form.getAvailableFrom());
        accommodation.setAvailableTo(form.getAvailableTo());

        String picturePath = uploadService.store(picture);
        if (picturePath != null) {
            accommodation.setPicturePath(picturePath);
        }
        return accommodationRepository.save(accommodation);
    }

    public Accommodation findOwnedBy(Long id, AppUser owner) {
        Accommodation accommodation = findById(id);
        if (!accommodation.getOwner().getId().equals(owner.getId())) {
            throw new IllegalArgumentException("This accommodation belongs to another owner.");
        }
        return accommodation;
    }

    @Transactional
    public void delete(Long id) {
        Accommodation accommodation = findById(id);
        reviewRepository.deleteByAccommodation(accommodation);
        bookingRepository.deleteByAccommodation(accommodation);
        accommodationRepository.delete(accommodation);
    }

    @Transactional
    public void deleteAllByOwner(AppUser owner) {
        for (Accommodation accommodation : accommodationRepository.findByOwnerOrderByName(owner)) {
            delete(accommodation.getId());
        }
    }
}
