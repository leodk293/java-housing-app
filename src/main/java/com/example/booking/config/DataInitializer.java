package com.example.booking.config;

import com.example.booking.model.Accommodation;
import com.example.booking.model.AppUser;
import com.example.booking.model.Role;
import com.example.booking.repository.AccommodationRepository;
import com.example.booking.repository.UserRepository;
import com.example.booking.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner seedData(
            UserService userService,
            UserRepository userRepository,
            AccommodationRepository accommodationRepository,
            PasswordEncoder passwordEncoder
    ) {
        return args -> {
            userService.createSystemAdmin();

            AppUser demoOwner = userRepository.findByEmail("owner@gmail.com").orElseGet(() -> {
                AppUser owner = new AppUser();
                owner.setName("Demo Owner");
                owner.setEmail("owner@gmail.com");
                owner.setPassword(passwordEncoder.encode("owner123"));
                owner.setRole(Role.OWNER);
                return userRepository.save(owner);
            });

            userRepository.findByEmail("tenant@gmail.com").orElseGet(() -> {
                AppUser tenant = new AppUser();
                tenant.setName("Demo Tenant");
                tenant.setEmail("tenant@gmail.com");
                tenant.setPassword(passwordEncoder.encode("tenant123"));
                tenant.setRole(Role.TENANT);
                return userRepository.save(tenant);
            });

            if (accommodationRepository.count() == 0) {
                Accommodation studio = new Accommodation();
                studio.setName("Sunny City Studio");
                studio.setPrice(new BigDecimal("65.00"));
                studio.setDescription("A bright studio close to the city center.");
                studio.setAvailableFrom(LocalDate.now().plusDays(1));
                studio.setAvailableTo(LocalDate.now().plusMonths(2));
                studio.setPicturePath("https://images.unsplash.com/photo-1522708323590-d24dbb6b0267?auto=format&fit=crop&w=900&q=80");
                studio.setOwner(demoOwner);
                accommodationRepository.save(studio);

                Accommodation villa = new Accommodation();
                villa.setName("Coastal Family Villa");
                villa.setPrice(new BigDecimal("180.00"));
                villa.setDescription("A spacious villa with sea views and private terrace.");
                villa.setAvailableFrom(LocalDate.now().plusDays(3));
                villa.setAvailableTo(LocalDate.now().plusMonths(3));
                villa.setPicturePath("https://images.unsplash.com/photo-1564013799919-ab600027ffc6?auto=format&fit=crop&w=900&q=80");
                villa.setOwner(demoOwner);
                accommodationRepository.save(villa);
            }
        };
    }
}
