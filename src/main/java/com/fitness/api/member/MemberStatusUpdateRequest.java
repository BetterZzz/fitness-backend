package com.fitness.api.member;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class MemberStatusUpdateRequest {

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
