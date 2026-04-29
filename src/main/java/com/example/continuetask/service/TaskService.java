package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.common.BizException;
import com.example.continuetask.persistence.entity.CheckinRecordEntity;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import com.example.continuetask.persistence.entity.OrderEntity;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.CheckinRecordMapper;
import com.example.continuetask.persistence.mapper.CheckinTaskMapper;
import com.example.continuetask.persistence.mapper.OrderMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TaskService {
    private static final DateTimeFormatter END_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final CheckinTaskMapper checkinTaskMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final PrizeGoodsPresentationService prizeGoodsPresentationService;
    private final ObjectMapper objectMapper;

    public TaskService(
            CheckinTaskMapper checkinTaskMapper,
            CheckinRecordMapper checkinRecordMapper,
            OrderMapper orderMapper,
            UserMapper userMapper,
            PrizeGoodsPresentationService prizeGoodsPresentationService,
            ObjectMapper objectMapper
    ) {
        this.checkinTaskMapper = checkinTaskMapper;
        this.checkinRecordMapper = checkinRecordMapper;
        this.orderMapper = orderMapper;
        this.userMapper = userMapper;
        this.prizeGoodsPresentationService = prizeGoodsPresentationService;
        this.objectMapper = objectMapper;
    }

    public Map<String, Object> groupedTasks() {
        List<CheckinTaskEntity> tasks = checkinTaskMapper.selectList(
                Wrappers.<CheckinTaskEntity>lambdaQuery()
                        .in(CheckinTaskEntity::getStatus, 0, 1)
                        .orderByAsc(CheckinTaskEntity::getEndTime)
        );
        Map<Long, List<Map<String, Object>>> prizeByTask = prizeGoodsPresentationService.prizeGoodsMapsByTasks(tasks);
        LocalDateTime now = LocalDateTime.now();
        List<Map<String, Object>> ongoingTasks = new ArrayList<>();
        List<Map<String, Object>> endedTasks = new ArrayList<>();

        for (CheckinTaskEntity t : tasks) {
            Map<String, Object> m = new HashMap<>();
            m.put("id", t.getId());
            m.put("title", t.getTitle());
            m.put("image", t.getImage());
            m.put("ruler", t.getRules());
            m.put("endTime", formatEndTime(t.getEndTime()));
            m.put("status", t.getStatus());
            m.put("prizeGoods", toPrizeGoodsJson(prizeByTask.getOrDefault(t.getId(), List.of())));
            boolean ended = t.getEndTime() != null && !t.getEndTime().isAfter(now);
            if (ended) {
                endedTasks.add(m);
            } else {
                ongoingTasks.add(m);
            }
        }

        Map<String, Object> grouped = new HashMap<>();
        grouped.put("ongoingTasks", ongoingTasks);
        grouped.put("endedTasks", endedTasks);
        return grouped;
    }

    private static String formatEndTime(LocalDateTime endTime) {
        return endTime == null ? null : endTime.format(END_TIME_FORMAT);
    }

    private String toPrizeGoodsJson(List<Map<String, Object>> prizeGoods) {
        try {
            return objectMapper.writeValueAsString(prizeGoods);
        } catch (JsonProcessingException e) {
            return "[]";
        }
    }

    public Map<String, Object> taskDetail(Long taskId, Long userId) {
        CheckinTaskEntity t = checkinTaskMapper.selectById(taskId);
        if (t == null) throw new BizException(404, "TASK_NOT_FOUND");
        CheckinRecordEntity r = null;
        if (userId != null) {
            r = checkinRecordMapper.selectOne(
                    Wrappers.<CheckinRecordEntity>lambdaQuery()
                            .eq(CheckinRecordEntity::getTaskId, taskId)
                            .eq(CheckinRecordEntity::getUserId, userId)
                            .last("limit 1")
            );
        }
        Map<String, Object> m = new HashMap<>();
        m.put("id", t.getId());
        m.put("title", t.getTitle());
        m.put("image", t.getImage());
        m.put("content", t.getContent());
        m.put("rules", t.getRules());
        m.put("endTime", formatEndTime(t.getEndTime()));
        m.put("status", t.getStatus());
        m.put("prizeGoods", toPrizeGoodsJson(
                prizeGoodsPresentationService.prizeGoodsMapsByTasks(List.of(t)).getOrDefault(t.getId(), List.of())));
        if (r != null) {
            Map<String, Object> my = new HashMap<>();
            my.put("recordId", r.getId());
            my.put("status", r.getStatus());
            my.put("imageUrl", r.getImageUrl());
            my.put("content", r.getContent());
            my.put("rejectReason", r.getRejectReason());
            m.put("myCheckin", my);
        }
        return m;
    }

    public Map<String, Object> taskWinner(Long taskId) {
        CheckinTaskEntity task = checkinTaskMapper.selectById(taskId);
        if (task == null) throw new BizException(404, "TASK_NOT_FOUND");
        List<Map<String, Object>> prizeGoods = prizeGoodsPresentationService
                .prizeGoodsMapsByTasks(List.of(task))
                .getOrDefault(task.getId(), List.of());
        List<Long> goodsIds = prizeGoods.stream()
                .map(m -> (Long) m.get("id"))
                .filter(id -> id != null)
                .toList();
        Map<Long, OrderEntity> winnerByGoodsId = new HashMap<>();
        if (!goodsIds.isEmpty()) {
            List<OrderEntity> winnerOrders = orderMapper.selectList(
                    Wrappers.<OrderEntity>lambdaQuery()
                            .eq(OrderEntity::getType, 1)
                            .eq(OrderEntity::getTaskId, task.getId())
                            .in(OrderEntity::getGoodsId, goodsIds)
                            .orderByDesc(OrderEntity::getId)
            );
            for (OrderEntity order : winnerOrders) {
                winnerByGoodsId.putIfAbsent(order.getGoodsId(), order);
            }
        }

        List<Map<String, Object>> enrichedPrizeGoods = new ArrayList<>();
        boolean hasWinner = false;
        for (Map<String, Object> g : prizeGoods) {
            Map<String, Object> row = new HashMap<>(g);
            Long goodsId = (Long) g.get("id");
            OrderEntity winner = goodsId == null ? null : winnerByGoodsId.get(goodsId);
            boolean goodsHasWinner = winner != null;
            row.put("hasWinner", goodsHasWinner);
            if (goodsHasWinner) {
                hasWinner = true;
                UserEntity winnerUser = userMapper.selectById(winner.getUserId());
                row.put("winnerUserId", winner.getUserId());
                row.put("winnerName", displayName(winnerUser, winner.getUserId()));
                row.put("winnerAvatarUrl", winnerUser == null ? null : winnerUser.getAvatarUrl());
                row.put("winnerOrderId", winner.getId());
            }
            enrichedPrizeGoods.add(row);
        }

        Map<String, Object> result = new HashMap<>();
        result.put("taskId", taskId);
        result.put("hasWinner", hasWinner);
        result.put("prizeGoods", enrichedPrizeGoods);
        return result;
    }

    private static String displayName(UserEntity user, Long userId) {
        if (user == null) {
            return "用户" + userId;
        }
        if (user.getXhsName() != null && !user.getXhsName().isBlank()) {
            return user.getXhsName();
        }
        if (user.getUsername() != null && !user.getUsername().isBlank()) {
            return user.getUsername();
        }
        return "用户" + userId;
    }
}

