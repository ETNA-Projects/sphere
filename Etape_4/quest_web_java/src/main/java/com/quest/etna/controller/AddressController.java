package com.quest.etna.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.quest.etna.model.Address;
import com.quest.etna.model.User;
import com.quest.etna.model.UserRole;
import com.quest.etna.repositories.AddressRepository;
import com.quest.etna.repositories.UserRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/address")
public class AddressController {

    /**
     * Logger
     */
    private static final Logger logger = LoggerFactory.getLogger(AddressController.class);

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<?> getAll(Authentication auth) {
        User currentUser = (User) auth.getPrincipal();

        if (currentUser.getRole() == UserRole.ROLE_ADMIN) {
            return ResponseEntity.ok(addressRepository.findAll());
        }

        return ResponseEntity.ok(addressRepository.findByUser(currentUser));
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Optional<Address> opt = addressRepository.findById(id);

        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Address not found"));
        }

        Address address = opt.get();

        if (address.getUser().getId() != currentUser.getId() && currentUser.getRole() != UserRole.ROLE_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
        }

        return ResponseEntity.ok(address);
    }

    @PostMapping
    public ResponseEntity<?> create(@Valid @RequestBody Address address, Authentication auth) {
        try {
            User currentUser = (User) auth.getPrincipal();
            address.setUser(currentUser);
            Address saved = addressRepository.save(address);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (Exception e) {
            logger.error("Erreur lors de la création de l'adresse", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Une erreur s'est produite lors de l'ajout de l'adresse"));
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> update(@PathVariable Long id, @RequestBody Map<String, Object> updates,
            Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Optional<Address> opt = addressRepository.findById(id);

        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Address not found"));
        }

        Address address = opt.get();

        if (address.getUser().getId() != currentUser.getId() && currentUser.getRole() != UserRole.ROLE_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
        }

        if (updates.containsKey("street"))
            address.setStreet((String) updates.get("street"));
        if (updates.containsKey("postalCode"))
            address.setPostalCode((String) updates.get("postalCode"));
        if (updates.containsKey("city"))
            address.setCity((String) updates.get("city"));
        if (updates.containsKey("country"))
            address.setCountry((String) updates.get("country"));

        Address updated = addressRepository.save(address);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id, Authentication auth) {
        User currentUser = (User) auth.getPrincipal();
        Optional<Address> opt = addressRepository.findById(id);

        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Address not found"));
        }

        Address address = opt.get();

        if (address.getUser().getId() != currentUser.getId() && currentUser.getRole() != UserRole.ROLE_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access denied"));
        }

        addressRepository.deleteById(id);
        return ResponseEntity.ok(Map.of("success", true));
    }
}
