package com.hashedin.huSpark.dto;

/**
 * Request for pricing quote: serviceId and durationMinutes
 */
public class PricingRequest {
    private Long serviceId;
    private int durationMinutes;
    private String coupon;

    public Long getServiceId() {
        return serviceId;
    }

    public void setServiceId(Long serviceId) {
        this.serviceId = serviceId;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public String getCoupon() {
        return coupon;
    }

    public void setCoupon(String coupon) {
        this.coupon = coupon;
    }
}
