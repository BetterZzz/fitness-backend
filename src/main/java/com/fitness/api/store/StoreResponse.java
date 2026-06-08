package com.fitness.api.store;

public class StoreResponse {

    private final Long id;
    private final String brandId;
    private final String name;
    private final String address;
    private final String phone;
    private final String status;

    public StoreResponse(Store store) {
        this.id = store.getId();
        this.brandId = store.getBrandId();
        this.name = store.getName();
        this.address = store.getAddress();
        this.phone = store.getPhone();
        this.status = store.getStatus();
    }

    public Long getId() {
        return id;
    }

    public String getBrandId() {
        return brandId;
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

    public String getStatus() {
        return status;
    }
}
