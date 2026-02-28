package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.UserRoleUpdateRequest;
import com.hashedin.huSpark.model.Role;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminControllerTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AdminController adminController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testListUsers_returnsPaged() {
        User u1 = new User();
        User u2 = new User();
        List<User> users = List.of(u1, u2);
        PageImpl<User> page = new PageImpl<>(users, PageRequest.of(0, 10), users.size());

        when(userRepository.findAll(any(Pageable.class))).thenReturn(page);

        ResponseEntity<?> resp = adminController.listUsers(0,10);

        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertTrue(resp.getBody() instanceof PageImpl);
        PageImpl<?> body = (PageImpl<?>) resp.getBody();
        assertEquals(2, body.getTotalElements());

        verify(userRepository, times(1)).findAll(any(Pageable.class));
    }

    @Test
    void testUpdateUserRoles_changesRoleAndSaves() {
        Long userId = 42L;
        User existing = new User();
        existing.setId(userId);
        existing.setRole(Role.ROLE_CUSTOMER);

        UserRoleUpdateRequest req = new UserRoleUpdateRequest();
        req.setRole(Role.ROLE_EXPERT);

        when(userRepository.findById(userId)).thenReturn(Optional.of(existing));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        ResponseEntity<Void> resp = adminController.updateUserRoles(userId, req);

        assertEquals(HttpStatus.NO_CONTENT, resp.getStatusCode());

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository, times(1)).save(captor.capture());
        User saved = captor.getValue();
        assertEquals(Role.ROLE_EXPERT, saved.getRole());
    }
}
