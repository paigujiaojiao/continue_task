package com.example.continuetask.api.admin.task.dto;

/**
 * 管理端抽奖/分配中奖礼品入参
 *
 * 规则：
 * - winnerUserId：可选；如果不传，后端从通过记录中随机抽取一个用户
 * - goodsId：可选；必须属于任务绑定的奖品之一。不传则从绑定列表中随机选一件
 */
public class DrawTaskRequest {
    private Long winnerUserId;
    private Long goodsId;

    public Long getWinnerUserId() {
        return winnerUserId;
    }

    public void setWinnerUserId(Long winnerUserId) {
        this.winnerUserId = winnerUserId;
    }

    public Long getGoodsId() {
        return goodsId;
    }

    public void setGoodsId(Long goodsId) {
        this.goodsId = goodsId;
    }
}

