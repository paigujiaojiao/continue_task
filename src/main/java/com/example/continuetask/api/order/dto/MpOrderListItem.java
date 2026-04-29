package com.example.continuetask.api.order.dto;

import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.entity.OrderEntity;

import java.time.LocalDateTime;

/**
 * 小程序端「我的订单」列表项（不含密码等敏感信息）。
 */
public class MpOrderListItem {
    private Long id;
    private Integer type;
    private Long goodsId;
    private String goodsName;
    private String goodsImage;
    private Integer status;
    private String trackingNumber;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private LocalDateTime createTime;

    public static MpOrderListItem from(OrderEntity o, GoodsEntity goods) {
        MpOrderListItem i = new MpOrderListItem();
        i.setId(o.getId());
        i.setType(o.getType());
        i.setGoodsId(o.getGoodsId());
        if (goods != null) {
            i.setGoodsName(goods.getName());
            i.setGoodsImage(goods.getImage());
        }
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

    public String getGoodsName() {
        return goodsName;
    }

    public void setGoodsName(String goodsName) {
        this.goodsName = goodsName;
    }

    public String getGoodsImage() {
        return goodsImage;
    }

    public void setGoodsImage(String goodsImage) {
        this.goodsImage = goodsImage;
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
