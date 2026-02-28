package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.ExpertOnboardingRequest;
import com.hashedin.huSpark.model.ExpertProfile;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.ExpertProfileRepository;
import com.hashedin.huSpark.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.security.Principal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class ExpertControllerTest {

    @Mock
    private ExpertProfileRepository expertProfileRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ExpertController expertController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void onboard_createsProfile() {
        User u = new User();
        u.setPhone("+922222222222");
        when(userRepository.findByPhone("+922222222222")).thenReturn(Optional.of(u));

        ExpertOnboardingRequest req = new ExpertOnboardingRequest();
        req.setBio("bio");
        req.setSkills("skills");

        ResponseEntity<Void> resp = expertController.onboard(() -> "+922222222222", req);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
    }
}
