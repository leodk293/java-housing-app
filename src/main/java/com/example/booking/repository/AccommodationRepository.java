package com.example.booking.repository;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccommodationRepository extends JpaRepository<Accommodation, Long> {

    List<Accommodation> findByOwnerOrderByName(AppUser owner);

    List<Accommodation> findByNameContainingIgnoreCaseOrderByName(String name);
}
