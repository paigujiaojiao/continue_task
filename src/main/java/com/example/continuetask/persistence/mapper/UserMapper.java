package com.example.continuetask.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.continuetask.persistence.entity.UserEntity;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface UserMapper extends BaseMapper<UserEntity> {

    @Select("SELECT * FROM `user` WHERE id = #{id} FOR UPDATE")
    UserEntity selectByIdForUpdate(@Param("id") Long id);

    /**
     * 定时重置：对指定 taskId，如果用户在该任务下没有 APPROVED 记录，则 continuous_num 归零。
     */
    @Update("""
            UPDATE `user` u
            SET u.continuous_num = 0
            WHERE u.continuous_num > 0
              AND NOT EXISTS (
                SELECT 1
                FROM checkin_record r
                WHERE r.task_id = #{taskId}
                  AND r.user_id = u.id
                  AND r.status = 1
              )
            """)
    int resetContinuousDaysForTask(@Param("taskId") Long taskId);
}

