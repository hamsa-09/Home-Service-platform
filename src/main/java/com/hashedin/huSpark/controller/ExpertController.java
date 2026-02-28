package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.ExpertOnboardingRequest;
import com.hashedin.huSpark.model.ExpertProfile;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.ExpertProfileRepository;
import com.hashedin.huSpark.repository.UserRepository;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

/**
 * Endpoints used by experts to onboard and by admin to approve/reject.
 */
@RestController
public class ExpertController {

    private static final Logger log = LoggerFactory.getLogger(ExpertController.class);

    private final ExpertProfileRepository expertProfileRepository;
    private final UserRepository userRepository;

    public ExpertController(ExpertProfileRepository expertProfileRepository, UserRepository userRepository) {
        this.expertProfileRepository = expertProfileRepository;
        this.userRepository = userRepository;
    }

    @PostMapping("/expert/onboarding")
    @PreAuthorize("hasRole('EXPERT')")
    public ResponseEntity<Void> onboard(Principal principal, @Valid @RequestBody ExpertOnboardingRequest req) {
        log.debug("POST /expert/onboarding by {}", principal.getName());
        User u = userRepository.findByPhone(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User not found"));
        ExpertProfile p = new ExpertProfile();
        p.setUser(u);
        p.setBio(req.getBio());
        p.setSkills(req.getSkills());
        p.setStatus("PENDING");
        expertProfileRepository.save(p);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @PostMapping("/admin/experts/{expertId}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> approveExpert(@PathVariable Long expertId) {
        log.debug("POST /admin/experts/{}/approve", expertId);
        ExpertProfile p = expertProfileRepository.findById(expertId).orElseThrow(() -> new IllegalArgumentException("Expert not found"));
        p.setStatus("APPROVED");
        expertProfileRepository.save(p);
        // also enable user or set role if needed
        User u = p.getUser();
        u.setRole(com.hashedin.huSpark.model.Role.ROLE_EXPERT);
        userRepository.save(u);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/admin/experts/{expertId}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> rejectExpert(@PathVariable Long expertId) {
        log.debug("POST /admin/experts/{}/reject", expertId);
        ExpertProfile p = expertProfileRepository.findById(expertId).orElseThrow(() -> new IllegalArgumentException("Expert not found"));
        p.setStatus("REJECTED");
        expertProfileRepository.save(p);
        return ResponseEntity.noContent().build();
    }
}
