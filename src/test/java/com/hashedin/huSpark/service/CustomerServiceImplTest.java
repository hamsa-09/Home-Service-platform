package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.AddressDto;
import com.hashedin.huSpark.model.Address;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.AddressRepository;
import com.hashedin.huSpark.repository.BookingRepository;
import com.hashedin.huSpark.repository.ServiceRepository;
import com.hashedin.huSpark.repository.UserRepository;
import com.hashedin.huSpark.service.impl.CustomerServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.security.Principal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

class CustomerServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private AddressRepository addressRepository;

    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private ServiceRepository serviceRepository;

    @InjectMocks
    private CustomerServiceImpl customerService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void createAddress_associatesUserAndReturnsDto() {
        User u = new User(); u.setId(3L); u.setPhone("+911234567890");
        when(userRepository.findByPhone(any(String.class))).thenReturn(java.util.Optional.of(u));

        Address a = new Address(); a.setId(9L);
        when(addressRepository.save(any(Address.class))).thenReturn(a);

        AddressDto dto = new AddressDto();
        dto.setLine1("L1");
        AddressDto result = customerService.createAddress((Principal) () -> "+911234567890", dto);
        assertNotNull(result);
        assertEquals(9L, result.getId());
    }

    @Test
    void listAddresses_returnsDtos() {
        User u = new User(); u.setId(4L); u.setPhone("+911234567891");
        when(userRepository.findByPhone(any(String.class))).thenReturn(java.util.Optional.of(u));

        when(addressRepository.findByUserId(4L)).thenReturn(List.of(new Address()));
        var list = customerService.listAddresses((Principal) () -> "+911234567891");
        assertEquals(1, list.size());
    }
}
