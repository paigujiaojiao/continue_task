package com.example.continuetask.api.admin.reward.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class SaveRewardConfigRequest {
    @NotNull
    @Positive
    private Integer thresholdDays;
    @NotNull
    private Integer rewardPoints;

    public Integer getThresholdDays() { return thresholdDays; }
    public void setThresholdDays(Integer thresholdDays) { this.thresholdDays = thresholdDays; }
    public Integer getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(Integer rewardPoints) { this.rewardPoints = rewardPoints; }
}

