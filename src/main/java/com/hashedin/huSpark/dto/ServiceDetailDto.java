package com.hashedin.huSpark.dto;

import java.math.BigDecimal;
import java.util.List;

public class ServiceDetailDto {
    private Long id;
    private String title;
    private String category;
    private BigDecimal basePrice;
    private String description;
    private List<AddonDto> addons;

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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<AddonDto> getAddons() {
        return addons;
    }

    public void setAddons(List<AddonDto> addons) {
        this.addons = addons;
    }
}
