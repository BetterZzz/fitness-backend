package com.fitness.api.product;

import java.math.BigDecimal;
import java.util.List;

public class CardProductResponse {

    private final Long id;
    private final String name;
    private final String type;
    private final BigDecimal price;
    private final Integer validDays;
    private final String benefits;
    private final List<Long> storeIds;
    private final List<String> storeNames;
    private final Boolean crossStore;
    private final Boolean reviewRequired;
    private final String status;
    private final String updatedAt;

    public CardProductResponse(CardProduct product, List<Long> storeIds, List<String> storeNames) {
        this.id = product.getId();
        this.name = product.getName();
        this.type = product.getType();
        this.price = product.getPrice();
        this.validDays = product.getValidDays();
        this.benefits = product.getBenefits();
        this.storeIds = storeIds;
        this.storeNames = storeNames;
        this.crossStore = product.getCrossStore();
        this.reviewRequired = product.getReviewRequired();
        this.status = product.getStatus();
        this.updatedAt = product.getUpdatedAt() == null ? null : product.getUpdatedAt().toString();
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Integer getValidDays() {
        return validDays;
    }

    public String getBenefits() {
        return benefits;
    }

    public List<Long> getStoreIds() {
        return storeIds;
    }

    public List<String> getStoreNames() {
        return storeNames;
    }

    public Boolean getCrossStore() {
        return crossStore;
    }

    public Boolean getReviewRequired() {
        return reviewRequired;
    }

    public String getStatus() {
        return status;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
