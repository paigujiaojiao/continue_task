package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import com.example.continuetask.persistence.mapper.CheckinTaskMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CheckinResetService {
    private static final Logger log = LoggerFactory.getLogger(CheckinResetService.class);

    private final UserMapper userMapper;
    private final CheckinTaskMapper checkinTaskMapper;

    /**
     * 每轮调度最多处理多少个过期任务，避免积压任务时单次全表 UPDATE user 次数过多导致 CPU/数据库飙高。
     */
    private final int maxTasksPerRun;

    public CheckinResetService(
            UserMapper userMapper,
            CheckinTaskMapper checkinTaskMapper,
            @Value("${app.scheduler.checkin-reset-max-tasks-per-run:30}") int maxTasksPerRun
    ) {
        this.userMapper = userMapper;
        this.checkinTaskMapper = checkinTaskMapper;
        this.maxTasksPerRun = Math.max(1, maxTasksPerRun);
    }

    /**
     * 任务到达 end_time 后由调度触发：
     * 1) 连续打卡归零逻辑；
     * 2) 将任务 status 置为 0（下线），停止用户打卡。
     */
    @Transactional
    public void resetForTask(Long taskId) {
        if (taskId == null) {
            return;
        }
        userMapper.resetContinuousDaysForTask(taskId);
        checkinTaskMapper.update(
                null,
                Wrappers.<CheckinTaskEntity>lambdaUpdate()
                        .set(CheckinTaskEntity::getStatus, 0)
                        .eq(CheckinTaskEntity::getId, taskId)
        );
    }

    /**
     * 兜底机制：下线所有 end_time <= now 且 status=1 的任务，避免因窗口扫描漏处理。
     */
    @Transactional
    public void resetExpiredOnlineTasks(LocalDateTime now) {
        if (now == null) {
            now = LocalDateTime.now();
        }
        List<CheckinTaskEntity> expiredOnlineTasks = checkinTaskMapper.selectList(
                Wrappers.<CheckinTaskEntity>lambdaQuery()
                        .eq(CheckinTaskEntity::getStatus, 1)
                        .le(CheckinTaskEntity::getEndTime, now)
                        .orderByAsc(CheckinTaskEntity::getId)
                        .last("LIMIT " + maxTasksPerRun)
        );
        if (expiredOnlineTasks.isEmpty()) {
            return;
        }
        if (expiredOnlineTasks.size() >= maxTasksPerRun) {
            log.warn("checkin reset: hit maxTasksPerRun={}, there may be more expired tasks next run", maxTasksPerRun);
        } else {
            log.info("checkin reset: processing {} expired online task(s)", expiredOnlineTasks.size());
        }
        for (CheckinTaskEntity task : expiredOnlineTasks) {
            resetForTask(task.getId());
        }
    }
}

