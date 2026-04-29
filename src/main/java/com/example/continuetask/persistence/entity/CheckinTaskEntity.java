package com.example.continuetask.persistence.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("checkin_task")
public class CheckinTaskEntity {
    @TableId
    private Long id;

    private String title;
    private String image;
    private String content;
    private String rules;

    @TableField("end_time")
    private LocalDateTime endTime;

    /**
     * 状态：发布/关闭（由业务自行定义 0/1）
     */
    private Integer status;

    /**
     * 基础打卡奖励积分（对应你文档里的 points_reward）
     */
    @TableField("points_reward")
    private Integer pointsReward;

    @TableField("prize_goods_id")
    private Long prizeGoodsId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getRules() {
        return rules;
    }

    public void setRules(String rules) {
        this.rules = rules;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalDateTime endTime) {
        this.endTime = endTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getPointsReward() {
        return pointsReward;
    }

    public void setPointsReward(Integer pointsReward) {
        this.pointsReward = pointsReward;
    }

    public Long getPrizeGoodsId() {
        return prizeGoodsId;
    }

    public void setPrizeGoodsId(Long prizeGoodsId) {
        this.prizeGoodsId = prizeGoodsId;
    }
}

