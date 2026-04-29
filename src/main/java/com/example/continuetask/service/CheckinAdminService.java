package com.example.continuetask.service;

import com.example.continuetask.common.BizException;
import com.example.continuetask.persistence.entity.CheckinRecordEntity;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import com.example.continuetask.persistence.entity.RewardConfigEntity;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.CheckinRecordMapper;
import com.example.continuetask.persistence.mapper.CheckinTaskMapper;
import com.example.continuetask.persistence.mapper.RewardConfigMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import com.example.continuetask.api.admin.checkin.dto.CheckinRecordListItem;
import com.example.continuetask.common.PageResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;

@Service
public class CheckinAdminService {
    private final CheckinRecordMapper checkinRecordMapper;
    private final CheckinTaskMapper checkinTaskMapper;
    private final RewardConfigMapper rewardConfigMapper;
    private final UserMapper userMapper;

    public CheckinAdminService(CheckinRecordMapper checkinRecordMapper,
                                CheckinTaskMapper checkinTaskMapper,
                                RewardConfigMapper rewardConfigMapper,
                                UserMapper userMapper) {
        this.checkinRecordMapper = checkinRecordMapper;
        this.checkinTaskMapper = checkinTaskMapper;
        this.rewardConfigMapper = rewardConfigMapper;
        this.userMapper = userMapper;
    }

    /**
     * 审核加分逻辑：
     * 当 status 更新为 APPROVED(1) 时：
     * 1) 用户 continuous_num + 1
     * 2) 发放基础奖励（task.points_reward）
     * 3) 触发连续奖励（threshold_days == continuous_num）
     */
    @Transactional
    public void audit(Long recordId, Integer status, String rejectReason) {
        if (recordId == null || status == null) {
            throw new BizException(400, "INVALID_PARAM");
        }

        CheckinRecordEntity record = checkinRecordMapper.selectByIdForUpdate(recordId);
        if (record == null) {
            throw new BizException(404, "CHECKIN_RECORD_NOT_FOUND");
        }

        record.setStatus(status);
        record.setRejectReason(status != null && status == 2 ? rejectReason : null);
        checkinRecordMapper.updateById(record);

        if (status != 1) {
            // 拒绝：不做任何积分/连打逻辑
            return;
        }

        // 注意：审核通过、积分增加、连续次数增加必须在同一个事务中完成。
        UserEntity user = userMapper.selectByIdForUpdate(record.getUserId());
        if (user == null) {
            throw new BizException(404, "USER_NOT_FOUND");
        }

        CheckinTaskEntity task = checkinTaskMapper.selectById(record.getTaskId());
        if (task == null) {
            throw new BizException(404, "CHECKIN_TASK_NOT_FOUND");
        }

        Integer baseReward = task.getPointsReward();
        if (baseReward == null) {
            baseReward = 0;
        }

        Integer continuousDays = user.getContinuousDays();
        if (continuousDays == null) {
            continuousDays = 0;
        }

        // 1) 连续次数 + 1（不校验时间顺序）
        continuousDays = continuousDays + 1;
        user.setContinuousDays(continuousDays);

        // 2) 基础奖励
        Integer totalPoints = user.getTotalPoints();
        if (totalPoints == null) {
            totalPoints = 0;
        }
        totalPoints = totalPoints + baseReward;

        // 3) 触发连续奖励（threshold_days == 当前 continuous_days）
        List<RewardConfigEntity> configs = rewardConfigMapper.findByThresholdDays(continuousDays);
        if (configs != null && !configs.isEmpty()) {
            int extra = 0;
            for (RewardConfigEntity cfg : configs) {
                if (cfg.getRewardPoints() != null) {
                    extra += cfg.getRewardPoints();
                }
            }
            totalPoints = totalPoints + extra;
        }

        // 4) 更新历史最高
        Integer maxContinuous = user.getMaxContinuousDays();
        if (maxContinuous == null) {
            maxContinuous = continuousDays;
        } else if (continuousDays > maxContinuous) {
            maxContinuous = continuousDays;
        }
        user.setMaxContinuousDays(maxContinuous);

        user.setTotalPoints(totalPoints);
        userMapper.updateById(user);
    }

    /**
     * 管理端：分页查看待审核记录。
     * 图片 URL 在这里完成 CDN 前缀与缩略图参数拼接（数据库存相对路径）。
     */
    public PageResponse<CheckinRecordListItem> listPending(int pageNum, int pageSize) {
        return listAll(pageNum, pageSize, 0, null);
    }

    /**
     * 管理端：分页查看全部打卡记录，可选按状态筛选（0=待审核,1=通过,2=驳回）。
     */
    public PageResponse<CheckinRecordListItem> listAll(int pageNum, int pageSize, Integer status, Long taskId) {
        int safePageNum = pageNum <= 0 ? 1 : pageNum;
        int safePageSize = pageSize <= 0 ? 10 : Math.min(pageSize, 100);

        Page<CheckinRecordEntity> page = new Page<>(safePageNum, safePageSize);
        LambdaQueryWrapper<CheckinRecordEntity> qw = Wrappers.<CheckinRecordEntity>lambdaQuery()
                .orderByDesc(CheckinRecordEntity::getId);
        if (status != null) {
            qw.eq(CheckinRecordEntity::getStatus, status);
        }
        if (taskId != null) {
            qw.eq(CheckinRecordEntity::getTaskId, taskId);
        }

        checkinRecordMapper.selectPage(page, qw);

        List<Long> taskIds = page.getRecords().stream()
                .map(CheckinRecordEntity::getTaskId)
                .distinct()
                .toList();
        Map<Long, CheckinTaskEntity> taskMap;
        if (taskIds.isEmpty()) {
            taskMap = Map.of();
        } else {
            taskMap = checkinTaskMapper.selectList(
                    Wrappers.<CheckinTaskEntity>lambdaQuery().in(CheckinTaskEntity::getId, taskIds)
            ).stream().collect(Collectors.toMap(CheckinTaskEntity::getId, t -> t, (a, b) -> a));
        }

        List<CheckinRecordListItem> items = page.getRecords().stream().map(r -> {
            CheckinRecordListItem item = new CheckinRecordListItem();
            item.setId(r.getId());
            item.setUserId(r.getUserId());
            item.setTaskId(r.getTaskId());
            CheckinTaskEntity t = taskMap.get(r.getTaskId());
            if (t != null) {
                item.setTaskTitle(t.getTitle());
                item.setTaskImage(t.getImage());
            }
            item.setStatus(r.getStatus());
            item.setContent(r.getContent());
            item.setImageUrl(r.getImageUrl());
            item.setRejectReason(r.getRejectReason());
            item.setCreateTime(r.getCreateTime());
            return item;
        }).collect(Collectors.toList());

        return new PageResponse<>(page.getTotal(), safePageNum, safePageSize, items);
    }
}

