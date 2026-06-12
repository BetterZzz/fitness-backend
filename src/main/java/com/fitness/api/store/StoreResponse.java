package com.fitness.api.store;

public class StoreResponse {

    private final Long id;
    private final String brandId;
    private final String code;
    private final String name;
    private final String address;
    private final String phone;
    private final String businessHours;
    private final Integer capacity;
    private final String status;
    private final String updatedAt;

    public StoreResponse(Store store) {
        this.id = store.getId();
        this.brandId = store.getBrandId();
        this.code = store.getCode();
        this.name = store.getName();
        this.address = store.getAddress();
        this.phone = store.getPhone();
        this.businessHours = store.getBusinessHours();
        this.capacity = store.getCapacity();
        this.status = store.getStatus();
        this.updatedAt = store.getUpdatedAt() == null ? null : store.getUpdatedAt().toString();
    }

    public Long getId() {
        return id;
    }

    public String getBrandId() {
        return brandId;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getBusinessHours() {
        return businessHours;
    }

    public Integer getCapacity() {
        return capacity;
    }

    public String getStatus() {
        return status;
    }

    public String getUpdatedAt() {
        return updatedAt;
    }
}
