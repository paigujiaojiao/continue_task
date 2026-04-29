package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.continuetask.api.checkin.dto.MyCheckinRecordItem;
import com.example.continuetask.api.checkin.dto.CheckinSubmitRequest;
import com.example.continuetask.common.BizException;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.CheckinRecordEntity;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import com.example.continuetask.persistence.mapper.CheckinRecordMapper;
import com.example.continuetask.persistence.mapper.CheckinTaskMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class CheckinService {
    private final CheckinRecordMapper checkinRecordMapper;
    private final CheckinTaskMapper checkinTaskMapper;

    public CheckinService(CheckinRecordMapper checkinRecordMapper, CheckinTaskMapper checkinTaskMapper) {
        this.checkinRecordMapper = checkinRecordMapper;
        this.checkinTaskMapper = checkinTaskMapper;
    }

    @Transactional
    public Long submit(Long userId, CheckinSubmitRequest request) {
        CheckinTaskEntity task = checkinTaskMapper.selectById(request.getTaskId());
        if (task == null) throw new BizException(404, "TASK_NOT_FOUND");
        if (task.getStatus() == null || task.getStatus() != 1) {
            throw new BizException(400, "TASK_CLOSED");
        }
        LocalDateTime now = LocalDateTime.now();
        if (!now.isBefore(task.getEndTime())) {
            throw new BizException(400, "TASK_ENDED");
        }

        CheckinRecordEntity record = checkinRecordMapper.selectOne(
                Wrappers.<CheckinRecordEntity>lambdaQuery()
                        .eq(CheckinRecordEntity::getUserId, userId)
                        .eq(CheckinRecordEntity::getTaskId, request.getTaskId())
                        .last("limit 1")
        );
        if (record == null) {
            record = new CheckinRecordEntity();
            record.setUserId(userId);
            record.setTaskId(request.getTaskId());
            record.setImageUrl(request.getImageUrl());
            record.setContent(request.getContent());
            record.setStatus(0);
            record.setCreateTime(LocalDateTime.now());
            checkinRecordMapper.insert(record);
        } else {
            // 修改后重置为待审核
            record.setImageUrl(request.getImageUrl());
            record.setContent(request.getContent());
            record.setStatus(0);
            record.setRejectReason(null);
            checkinRecordMapper.updateById(record);
        }
        return record.getId();
    }

    public PageResponse<MyCheckinRecordItem> myRecords(Long userId, int pageNum, int pageSize) {
        int pn = Math.max(1, pageNum);
        int ps = Math.min(100, Math.max(1, pageSize));

        Page<CheckinRecordEntity> page = new Page<>(pn, ps);
        checkinRecordMapper.selectPage(page, Wrappers.<CheckinRecordEntity>lambdaQuery()
                .eq(CheckinRecordEntity::getUserId, userId)
                .orderByDesc(CheckinRecordEntity::getId));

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

        List<MyCheckinRecordItem> list = page.getRecords().stream().map(r -> {
            MyCheckinRecordItem item = new MyCheckinRecordItem();
            item.setId(r.getId());
            item.setTaskId(r.getTaskId());
            CheckinTaskEntity t = taskMap.get(r.getTaskId());
            if (t != null) {
                item.setTaskTitle(t.getTitle());
                item.setTaskImage(t.getImage());
            }
            item.setStatus(r.getStatus());
            item.setImageUrl(r.getImageUrl());
            item.setContent(r.getContent());
            item.setRejectReason(r.getRejectReason());
            item.setCreateTime(r.getCreateTime());
            return item;
        }).toList();

        return new PageResponse<>(page.getTotal(), pn, ps, list);
    }
}

