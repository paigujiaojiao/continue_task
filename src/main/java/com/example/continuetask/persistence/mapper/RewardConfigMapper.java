package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.RewardConfigEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RewardConfigMapper extends BaseMapper<RewardConfigEntity> {

    @Select("SELECT * FROM reward_config WHERE threshold_days = #{thresholdDays}")
    List<RewardConfigEntity> findByThresholdDays(@Param("thresholdDays") Integer thresholdDays);
}

