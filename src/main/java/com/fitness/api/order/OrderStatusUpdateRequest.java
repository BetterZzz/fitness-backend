package com.fitness.api.order;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

public class OrderStatusUpdateRequest {

    @NotBlank
    @Pattern(regexp = "created|pending_payment|paid|fulfilled|completed|refund_requested|partially_refunded|refunded|cancelled")
    private String status;

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
