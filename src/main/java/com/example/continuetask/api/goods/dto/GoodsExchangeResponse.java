package com.example.continuetask.api.goods.dto;

public class GoodsExchangeResponse {
    private Long orderId;
    private Integer status;

    public GoodsExchangeResponse() {
    }

    public GoodsExchangeResponse(Long orderId, Integer status) {
        this.orderId = orderId;
        this.status = status;
    }

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }
}

