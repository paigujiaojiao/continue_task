package com.example.continuetask.api.order.dto;

import jakarta.validation.constraints.NotNull;

public class ConfirmReceivedRequest {
    @NotNull
    private Long orderId;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }
}

