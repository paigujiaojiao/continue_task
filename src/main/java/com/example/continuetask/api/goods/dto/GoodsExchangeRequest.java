package com.example.continuetask.api.goods.dto;

import jakarta.validation.constraints.NotNull;

public class GoodsExchangeRequest {
    @NotNull
    private Long goodsId;

    public Long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }
}

