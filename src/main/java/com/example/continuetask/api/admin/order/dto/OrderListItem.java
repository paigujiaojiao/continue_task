package com.example.continuetask.api.admin.order.dto;

import com.example.continuetask.persistence.entity.OrderEntity;

import java.time.LocalDateTime;

public class OrderListItem {
    private Long id;
    private Long userId;
    private Integer type;
    private Long goodsId;
    private Integer status;
    private String trackingNumber;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private LocalDateTime createTime;

    public static OrderListItem from(OrderEntity o) {
        OrderListItem i = new OrderListItem();
        i.setId(o.getId());
        i.setUserId(o.getUserId());
        i.setType(o.getType());
        i.setGoodsId(o.getGoodsId());
        i.setStatus(o.getStatus());
        i.setTrackingNumber(o.getTrackingNumber());
        i.setReceiverName(o.getReceiverName());
        i.setReceiverPhone(o.getReceiverPhone());
        i.setReceiverAddress(o.getReceiverAddress());
        i.setCreateTime(o.getCreateTime());
        return i;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Integer getType() {
        return type;
    }

    public void setType(Integer type) {
        this.type = type;
    }

    public Long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getTrackingNumber() {
        return trackingNumber;
    }

    public void setTrackingNumber(String trackingNumber) {
        this.trackingNumber = trackingNumber;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public void setReceiverName(String receiverName) {
        this.receiverName = receiverName;
    }

    public String getReceiverPhone() {
        return receiverPhone;
    }

    public void setReceiverPhone(String receiverPhone) {
        this.receiverPhone = receiverPhone;
    }

    public String getReceiverAddress() {
        return receiverAddress;
    }

    public void setReceiverAddress(String receiverAddress) {
        this.receiverAddress = receiverAddress;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
