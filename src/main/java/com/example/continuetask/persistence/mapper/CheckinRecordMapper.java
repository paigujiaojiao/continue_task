package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.CheckinRecordEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface CheckinRecordMapper extends BaseMapper<CheckinRecordEntity> {

    @Select("SELECT * FROM checkin_record WHERE id = #{id} FOR UPDATE")
    CheckinRecordEntity selectByIdForUpdate(@Param("id") Long id);

    @Select("""
            SELECT COUNT(DISTINCT user_id)
            FROM checkin_record
            WHERE status = 1
              AND create_time >= #{start}
              AND create_time < #{end}
            """)
    long countDistinctApprovedUsersBetween(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);

    @Select("""
            SELECT user_id AS userId, COUNT(*) AS score
            FROM checkin_record
            WHERE status = 1
              AND create_time >= #{start}
              AND create_time < #{end}
            GROUP BY user_id
            ORDER BY score DESC, user_id ASC
            LIMIT #{limit} OFFSET #{offset}
            """)
    List<Map<String, Object>> selectApprovedCountRankBetween(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end,
            @Param("limit") int limit,
            @Param("offset") long offset
    );
}

