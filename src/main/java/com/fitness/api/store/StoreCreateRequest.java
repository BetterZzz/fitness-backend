package com.fitness.api.store;

import javax.validation.constraints.NotBlank;

public class StoreCreateRequest {

    @NotBlank
    private String brandId;

    @NotBlank
    private String name;

    @NotBlank
    private String address;

    private String phone;

    public String getBrandId() {
        return brandId;
    }

    public void setBrandId(String brandId) {
        this.brandId = brandId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
}
