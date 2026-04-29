package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.api.admin.reward.dto.SaveRewardConfigRequest;
import com.example.continuetask.api.admin.reward.dto.SaveRewardConfigsRequest;
import com.example.continuetask.common.BizException;
import com.example.continuetask.persistence.entity.RewardConfigEntity;
import com.example.continuetask.persistence.mapper.RewardConfigMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AdminRewardService {
    private final RewardConfigMapper rewardConfigMapper;

    public AdminRewardService(RewardConfigMapper rewardConfigMapper) {
        this.rewardConfigMapper = rewardConfigMapper;
    }

    @Transactional
    public List<Long> saveBatch(SaveRewardConfigsRequest req) {
        List<Long> ids = new ArrayList<>();
        for (SaveRewardConfigRequest item : req.getConfigs()) {
            ids.add(upsertOne(item));
        }
        return ids;
    }

    private Long upsertOne(SaveRewardConfigRequest req) {
        RewardConfigEntity cfg = rewardConfigMapper.selectOne(
                Wrappers.<RewardConfigEntity>lambdaQuery()
                        .eq(RewardConfigEntity::getThresholdDays, req.getThresholdDays())
                        .last("limit 1")
        );
        if (cfg == null) {
            cfg = new RewardConfigEntity();
        }
        cfg.setThresholdDays(req.getThresholdDays());
        cfg.setRewardPoints(req.getRewardPoints());
        if (cfg.getId() == null) {
            rewardConfigMapper.insert(cfg);
        } else {
            rewardConfigMapper.updateById(cfg);
        }
        return cfg.getId();
    }

    public List<Map<String, Object>> listAll() {
        List<RewardConfigEntity> list = rewardConfigMapper.selectList(
                Wrappers.<RewardConfigEntity>lambdaQuery()
                        .orderByAsc(RewardConfigEntity::getThresholdDays)
        );
        return list.stream().map(e -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", e.getId());
            m.put("thresholdDays", e.getThresholdDays());
            m.put("rewardPoints", e.getRewardPoints());
            return m;
        }).collect(Collectors.toList());
    }

    public void deleteById(Long id) {
        if (id == null) {
            throw new BizException(400, "INVALID_PARAM");
        }
        RewardConfigEntity e = rewardConfigMapper.selectById(id);
        if (e == null) {
            throw new BizException(404, "REWARD_CONFIG_NOT_FOUND");
        }
        rewardConfigMapper.deleteById(id);
    }
}

