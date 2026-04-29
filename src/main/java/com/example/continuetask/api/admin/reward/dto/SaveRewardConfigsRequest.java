package com.example.continuetask.api.admin.reward.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 批量保存连续打卡奖励（按 thresholdDays 唯一 upsert）。
 */
public class SaveRewardConfigsRequest {
    @NotEmpty
    @Valid
    private List<SaveRewardConfigRequest> configs;

    public List<SaveRewardConfigRequest> getConfigs() {
        return configs;
    }

    public void setConfigs(List<SaveRewardConfigRequest> configs) {
        this.configs = configs;
    }
}
