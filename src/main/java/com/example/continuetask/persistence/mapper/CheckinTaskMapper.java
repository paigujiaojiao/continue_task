package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

public interface CheckinTaskMapper extends BaseMapper<CheckinTaskEntity> {

    @Select("""
            SELECT id, title, image, content, rules, end_time, status, points_reward, prize_goods_id
            FROM checkin_task
            WHERE end_time > #{start}
              AND end_time <= #{end}
              AND status = 1
            """)
    List<CheckinTaskEntity> selectTasksEndedBetween(@Param("start") LocalDateTime start,
                                                       @Param("end") LocalDateTime end);
}

