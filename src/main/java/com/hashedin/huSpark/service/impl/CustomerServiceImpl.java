package com.hashedin.huSpark.service.impl;

import com.hashedin.huSpark.dto.AddressDto;
import com.hashedin.huSpark.dto.BookingDto;
import com.hashedin.huSpark.dto.BookingRequest;
import com.hashedin.huSpark.model.Address;
import com.hashedin.huSpark.model.Booking;
import com.hashedin.huSpark.model.ServiceEntity;
import com.hashedin.huSpark.model.User;
import com.hashedin.huSpark.repository.AddressRepository;
import com.hashedin.huSpark.repository.BookingRepository;
import com.hashedin.huSpark.repository.ServiceRepository;
import com.hashedin.huSpark.repository.UserRepository;
import com.hashedin.huSpark.service.CustomerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.security.Principal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {

    private static final Logger log = LoggerFactory.getLogger(CustomerServiceImpl.class);

    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;

    public CustomerServiceImpl(UserRepository userRepository, AddressRepository addressRepository, BookingRepository bookingRepository, ServiceRepository serviceRepository) {
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.bookingRepository = bookingRepository;
        this.serviceRepository = serviceRepository;
    }

    private User currentUser(Principal principal) {
        return userRepository.findByPhone(principal.getName()).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    @Override
    public AddressDto createAddress(Principal principal, AddressDto dto) {
        User u = currentUser(principal);
        Address a = new Address();
        a.setUser(u);
        a.setLine1(dto.getLine1());
        a.setLine2(dto.getLine2());
        a.setCity(dto.getCity());
        a.setState(dto.getState());
        a.setPostalCode(dto.getPostalCode());
        Address saved = addressRepository.save(a);
        dto.setId(saved.getId());
        return dto;
    }

    @Override
    public List<AddressDto> listAddresses(Principal principal) {
        User u = currentUser(principal);
        return addressRepository.findByUserId(u.getId()).stream().map(a -> {
            AddressDto d = new AddressDto();
            d.setId(a.getId());
            d.setLine1(a.getLine1());
            d.setLine2(a.getLine2());
            d.setCity(a.getCity());
            d.setState(a.getState());
            d.setPostalCode(a.getPostalCode());
            return d;
        }).collect(Collectors.toList());
    }

    @Override
    public BookingDto createBooking(Principal principal, BookingRequest req) {
        User u = currentUser(principal);
        ServiceEntity s = serviceRepository.findById(req.getServiceId()).orElseThrow(() -> new IllegalArgumentException("Service not found"));
        Address a = addressRepository.findById(req.getAddressId()).orElseThrow(() -> new IllegalArgumentException("Address not found"));

        Booking b = new Booking();
        b.setCustomer(u);
        b.setService(s);
        b.setAddress(a);
        b.setDurationMinutes(req.getDurationMinutes());
        b.setScheduledStartTime(req.getScheduledStartTime());
        b.setStatus("PENDING_PAYMENT");
        b.setEta("30-40");
        Booking saved = bookingRepository.save(b);

        BookingDto dto = new BookingDto();
        dto.setId(saved.getId());
        dto.setServiceId(saved.getService().getId());
        dto.setAddressId(saved.getAddress() != null ? saved.getAddress().getId() : null);
        dto.setStatus(saved.getStatus());
        dto.setCreatedAt(saved.getCreatedAt());
        dto.setScheduledStartTime(saved.getScheduledStartTime());
        dto.setDurationMinutes(saved.getDurationMinutes());
        dto.setEta(saved.getEta());
        return dto;
    }

    @Override
    public Page<BookingDto> listBookings(Principal principal, Pageable pageable) {
        User u = currentUser(principal);
        Page<Booking> page = bookingRepository.findByCustomerId(u.getId(), pageable);
        List<BookingDto> items = page.getContent().stream().map(b -> {
            BookingDto d = new BookingDto();
            d.setId(b.getId());
            d.setServiceId(b.getService().getId());
            d.setAddressId(b.getAddress() != null ? b.getAddress().getId() : null);
            d.setStatus(b.getStatus());
            d.setCreatedAt(b.getCreatedAt());
            d.setScheduledStartTime(b.getScheduledStartTime());
            d.setDurationMinutes(b.getDurationMinutes());
            d.setEta(b.getEta());
            return d;
        }).collect(Collectors.toList());
        return new PageImpl<>(items, pageable, page.getTotalElements());
    }

    @Override
    public BookingDto getBooking(Principal principal, Long bookingId) {
        User u = currentUser(principal);
        Booking b = bookingRepository.findById(bookingId).orElseThrow(() -> new IllegalArgumentException("Booking not found"));
        if (!b.getCustomer().getId().equals(u.getId())) throw new IllegalArgumentException("Not authorized");
        BookingDto d = new BookingDto();
        d.setId(b.getId());
        d.setServiceId(b.getService().getId());
        d.setAddressId(b.getAddress() != null ? b.getAddress().getId() : null);
        d.setStatus(b.getStatus());
        d.setCreatedAt(b.getCreatedAt());
        d.setScheduledStartTime(b.getScheduledStartTime());
        d.setDurationMinutes(b.getDurationMinutes());
        d.setEta(b.getEta());
        return d;
    }

    @Override
    public com.hashedin.huSpark.dto.ProfileDto getProfile(Principal principal) {
        User u = currentUser(principal);
        com.hashedin.huSpark.dto.ProfileDto p = new com.hashedin.huSpark.dto.ProfileDto();
        p.setId(u.getId());
        p.setPhone(u.getPhone());
        p.setEmail(u.getEmail());
        p.setFullName(u.getFullName());
        p.setCreatedAt(u.getCreatedAt());
        return p;
    }

    @Override
    public void updateProfile(Principal principal, com.hashedin.huSpark.dto.ProfileDto profile) {
        User u = currentUser(principal);
        if (profile.getEmail() != null) u.setEmail(profile.getEmail());
        if (profile.getFullName() != null) u.setFullName(profile.getFullName());
        userRepository.save(u);
    }

}
