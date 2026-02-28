package com.hashedin.huSpark.dto;

import java.math.BigDecimal;
import java.time.Instant;

public class PaymentRequest {
    private Long bookingId;
    private BigDecimal amount;
    private String currency;
    private String method;

    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
}
