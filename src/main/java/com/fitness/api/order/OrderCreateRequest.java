package com.fitness.api.order;

import java.util.List;
import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;

public class OrderCreateRequest {

    @NotNull
    private Long memberId;

    @NotNull
    private Long storeId;

    @NotBlank
    @Pattern(regexp = "membership_card|session_card|stored_value_card|trial_card|private_lesson_package")
    private String businessType;

    @NotBlank
    @Pattern(regexp = "wechat_pay|cash|bank_card|transfer")
    private String paymentChannel;

    @NotNull
    private Boolean invoiceRequired;

    private String remark;

    @Valid
    @NotEmpty
    private List<OrderItemCreateRequest> items;

    public Long getMemberId() {
        return memberId;
    }

    public void setMemberId(Long memberId) {
        this.memberId = memberId;
    }

    public Long getStoreId() {
        return storeId;
    }

    public void setStoreId(Long storeId) {
        this.storeId = storeId;
    }

    public String getBusinessType() {
        return businessType;
    }

    public void setBusinessType(String businessType) {
        this.businessType = businessType;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public void setPaymentChannel(String paymentChannel) {
        this.paymentChannel = paymentChannel;
    }

    public Boolean getInvoiceRequired() {
        return invoiceRequired;
    }

    public void setInvoiceRequired(Boolean invoiceRequired) {
        this.invoiceRequired = invoiceRequired;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public List<OrderItemCreateRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemCreateRequest> items) {
        this.items = items;
    }
}
