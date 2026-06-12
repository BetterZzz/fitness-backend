package com.fitness.api.store;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class StoreStatusUpdateRequest {

    @NotBlank
    @Pattern(regexp = "active|inactive")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
