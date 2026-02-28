package com.hashedin.huSpark.dto;

import java.math.BigDecimal;

public class PricingResponse {
    private BigDecimal total;
    private String currency = "INR";

    public PricingResponse() {}

    public PricingResponse(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }
}
