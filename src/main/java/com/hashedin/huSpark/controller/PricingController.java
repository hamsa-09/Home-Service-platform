package com.hashedin.huSpark.controller;

import com.hashedin.huSpark.dto.PricingRequest;
import com.hashedin.huSpark.dto.PricingResponse;
import com.hashedin.huSpark.model.ServiceEntity;
import com.hashedin.huSpark.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Pricing endpoint that calculates a simple quote for a service and duration.
 */
@RestController
@RequestMapping("/pricing")
public class PricingController {

    private static final Logger log = LoggerFactory.getLogger(PricingController.class);

    private final ServiceRepository serviceRepository;

    public PricingController(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    @GetMapping("/quote")
    public ResponseEntity<PricingResponse> quote(@RequestParam Long serviceId, @RequestParam int durationMinutes, @RequestParam(required = false) String coupon) {
        if (serviceId == null || durationMinutes <= 0) {
            return ResponseEntity.badRequest().build();
        }

        ServiceEntity s = serviceRepository.findById(serviceId).orElseThrow(() -> new IllegalArgumentException("Service not found"));

        BigDecimal base = s.getBasePrice();
        // pricing policy: first 60 minutes = base; each additional full hour = 90 per hour
        BigDecimal total = base;
        if (durationMinutes > 60) {
            int extraMins = durationMinutes - 60;
            int hours = (int) Math.ceil(extraMins / 60.0);
            total = total.add(new BigDecimal(90).multiply(new BigDecimal(hours)));
        }

        // coupon NEW50 flat discount
        if (coupon != null && coupon.equalsIgnoreCase("NEW50")) {
            total = total.subtract(new BigDecimal(50));
            if (total.compareTo(BigDecimal.ZERO) < 0) total = BigDecimal.ZERO;
        }

        PricingResponse resp = new PricingResponse(total.setScale(2, RoundingMode.HALF_UP));
        return ResponseEntity.ok(resp);
    }
}
