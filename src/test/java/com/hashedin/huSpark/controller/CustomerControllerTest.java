package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.AddressDto;
import com.hashedin.huSpark.service.CustomerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

class CustomerControllerTest {

    @Mock
    private CustomerService customerService;

    @InjectMocks
    private CustomerController customerController;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void listAddresses_returnsOk() {
        when(customerService.listAddresses((Principal) any())).thenReturn(List.of(new AddressDto()));
        ResponseEntity<?> resp = customerController.listAddresses(() -> "+911234567890");
        assertEquals(HttpStatus.OK, resp.getStatusCode());
    }

    private static Principal any() {
        return () -> "+911234567890";
    }
}
