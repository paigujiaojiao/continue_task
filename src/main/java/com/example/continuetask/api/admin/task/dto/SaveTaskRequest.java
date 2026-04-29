package com.example.continuetask.api.admin.task.dto;

import com.example.continuetask.common.json.FlexibleLocalDateTimeDeserializer;
import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public class SaveTaskRequest {
    private Long id;
    @NotBlank
    private String title;
    private String image;
    private String content;
    private String rules;
    @NotNull
    @JsonDeserialize(using = FlexibleLocalDateTimeDeserializer.class)
    private LocalDateTime endTime;
    @NotNull
    private Integer status;
    private Integer pointsReward;
    /** 任务绑定奖品（可多选，顺序保留）；空或 null 表示不绑定。兼容前端字段名 prizeGoodsId */
    @JsonAlias("prizeGoodsId")
    private List<Long> prizeGoodsIds;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public String getRules() { return rules; }
    public void setRules(String rules) { this.rules = rules; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public Integer getStatus() { return status; }
    public void setStatus(Integer status) { this.status = status; }
    public Integer getPointsReward() { return pointsReward; }
    public void setPointsReward(Integer pointsReward) { this.pointsReward = pointsReward; }

    public List<Long> getPrizeGoodsIds() {
        return prizeGoodsIds;
    }

    public void setPrizeGoodsIds(List<Long> prizeGoodsIds) {
        this.prizeGoodsIds = prizeGoodsIds;
    }
}

