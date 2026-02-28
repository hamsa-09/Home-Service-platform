package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.UserRoleUpdateRequest;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.UserRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * Minimal admin APIs to manage users and the catalog.
 */
@RestController
@RequestMapping("/admin")
public class AdminController {

    private static final Logger log = LoggerFactory.getLogger(AdminController.class);

    private final UserRepository userRepository;

    public AdminController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Page<User>> listUsers(@RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size) {
        log.debug("GET /admin/users page={} size={}", page, size);
        Page<User> p = userRepository.findAll(PageRequest.of(page, size));
        return ResponseEntity.ok(p);
    }

    @PatchMapping("/users/{userId}/roles")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> updateUserRoles(@PathVariable Long userId, @Valid @RequestBody UserRoleUpdateRequest req) {
        log.debug("PATCH /admin/users/{}/roles {}", userId, req.getRole());
        User u = userRepository.findById(userId).orElseThrow(() -> new IllegalArgumentException("User not found"));
        u.setRole(req.getRole());
        userRepository.save(u);
        return ResponseEntity.noContent().build();
    }
}
