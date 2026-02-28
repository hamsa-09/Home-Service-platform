package com.hashedin.huSpark.service;

import com.hashedin.huSpark.dto.AddressDto;
import com.hashedin.huSpark.dto.BookingDto;
import com.hashedin.huSpark.dto.BookingRequest;
import com.hashedin.huSpark.dto.ProfileDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.security.Principal;
import java.util.List;

public interface CustomerService {
    AddressDto createAddress(Principal principal, AddressDto dto);
    List<AddressDto> listAddresses(Principal principal);
    BookingDto createBooking(Principal principal, BookingRequest req);
    Page<BookingDto> listBookings(Principal principal, Pageable pageable);
    BookingDto getBooking(Principal principal, Long bookingId);
    ProfileDto getProfile(Principal principal);
    void updateProfile(Principal principal, ProfileDto profile);
}
