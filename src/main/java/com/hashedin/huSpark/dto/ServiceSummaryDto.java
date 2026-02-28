package com.hashedin.huSpark.dto;

import java.math.BigDecimal;

/**
 * Summary DTO used in listing services.
 */
public class ServiceSummaryDto {
    private Long id;
    private String title;
    private String category;
    private BigDecimal basePrice;

    // getters/setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }
}
