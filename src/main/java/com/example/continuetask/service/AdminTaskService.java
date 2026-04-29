package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.continuetask.api.admin.task.dto.SaveTaskRequest;
import com.example.continuetask.common.BizException;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.CheckinRecordEntity;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import com.example.continuetask.persistence.entity.CheckinTaskPrizeGoodsEntity;
import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.entity.OrderEntity;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.CheckinRecordMapper;
import com.example.continuetask.persistence.mapper.CheckinTaskMapper;
import com.example.continuetask.persistence.mapper.CheckinTaskPrizeGoodsMapper;
import com.example.continuetask.persistence.mapper.GoodsMapper;
import com.example.continuetask.persistence.mapper.OrderMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

import com.example.continuetask.api.admin.task.dto.DrawTaskRequest;

@Service
public class AdminTaskService {
    private final CheckinTaskMapper checkinTaskMapper;
    private final CheckinRecordMapper checkinRecordMapper;
    private final OrderMapper orderMapper;
    private final GoodsMapper goodsMapper;
    private final UserMapper userMapper;
    private final CheckinTaskPrizeGoodsMapper checkinTaskPrizeGoodsMapper;
    private final PrizeGoodsPresentationService prizeGoodsPresentationService;

    public AdminTaskService(
            CheckinTaskMapper checkinTaskMapper,
            CheckinRecordMapper checkinRecordMapper,
            OrderMapper orderMapper,
            GoodsMapper goodsMapper,
            UserMapper userMapper,
            CheckinTaskPrizeGoodsMapper checkinTaskPrizeGoodsMapper,
            PrizeGoodsPresentationService prizeGoodsPresentationService
    ) {
        this.checkinTaskMapper = checkinTaskMapper;
        this.checkinRecordMapper = checkinRecordMapper;
        this.orderMapper = orderMapper;
        this.goodsMapper = goodsMapper;
        this.userMapper = userMapper;
        this.checkinTaskPrizeGoodsMapper = checkinTaskPrizeGoodsMapper;
        this.prizeGoodsPresentationService = prizeGoodsPresentationService;
    }

    public PageResponse<Map<String, Object>> listAllTasks(int pageNum, int pageSize, Integer status) {
        Page<CheckinTaskEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CheckinTaskEntity> w = Wrappers.lambdaQuery();
        if (status != null) {
            w.eq(CheckinTaskEntity::getStatus, status);
        }
        w.orderByDesc(CheckinTaskEntity::getId);
        checkinTaskMapper.selectPage(page, w);
        Map<Long, List<Map<String, Object>>> prizeByTask =
                prizeGoodsPresentationService.prizeGoodsMapsByTasks(page.getRecords());
        List<Map<String, Object>> list = page.getRecords().stream().map(t -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", t.getId());
            m.put("title", t.getTitle());
            m.put("image", t.getImage());
            m.put("content", t.getContent());
            m.put("rules", t.getRules());
            m.put("endTime", t.getEndTime());
            m.put("status", t.getStatus());
            m.put("pointsReward", t.getPointsReward());
            List<Map<String, Object>> prizeGoods = markPrizeGoodsWithWinner(t, prizeByTask.getOrDefault(t.getId(), List.of()));
            m.put("prizeGoods", prizeGoods);
            m.put("winnerList", buildWinnerList(t));
            return m;
        }).collect(Collectors.toList());
        return new PageResponse<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Transactional
    public Long saveTask(SaveTaskRequest req) {
        CheckinTaskEntity t;
        if (req.getId() == null) {
            t = new CheckinTaskEntity();
        } else {
            t = checkinTaskMapper.selectById(req.getId());
            if (t == null) throw new BizException(404, "TASK_NOT_FOUND");
        }
        t.setTitle(req.getTitle());
        t.setImage(req.getImage());
        t.setContent(req.getContent());
        t.setRules(req.getRules());
        t.setEndTime(req.getEndTime());
        t.setStatus(req.getStatus());
        t.setPointsReward(req.getPointsReward() == null ? 0 : req.getPointsReward());
        List<Long> prizeIds = dedupePrizeGoodsIds(req.getPrizeGoodsIds());
        for (Long gid : prizeIds) {
            GoodsEntity g = goodsMapper.selectById(gid);
            if (g == null) {
                throw new BizException(400, "GOODS_NOT_FOUND");
            }
        }
        t.setPrizeGoodsId(prizeIds.isEmpty() ? null : prizeIds.get(0));
        if (req.getId() == null) {
            checkinTaskMapper.insert(t);
        } else {
            checkinTaskMapper.updateById(t);
        }
        Long taskId = t.getId();
        checkinTaskPrizeGoodsMapper.delete(
                Wrappers.<CheckinTaskPrizeGoodsEntity>lambdaQuery()
                        .eq(CheckinTaskPrizeGoodsEntity::getTaskId, taskId)
        );
        int ord = 0;
        for (Long gid : prizeIds) {
            CheckinTaskPrizeGoodsEntity row = new CheckinTaskPrizeGoodsEntity();
            row.setTaskId(taskId);
            row.setGoodsId(gid);
            row.setSortOrder(ord++);
            checkinTaskPrizeGoodsMapper.insert(row);
        }
        return taskId;
    }

    private static List<Long> dedupePrizeGoodsIds(List<Long> raw) {
        if (raw == null || raw.isEmpty()) {
            return List.of();
        }
        LinkedHashSet<Long> set = new LinkedHashSet<>();
        for (Long id : raw) {
            if (id != null) {
                set.add(id);
            }
        }
        return new ArrayList<>(set);
    }

    @Transactional
    public Map<String, Object> draw(Long taskId, DrawTaskRequest req) {
        CheckinTaskEntity task = checkinTaskMapper.selectById(taskId);
        if (task == null) throw new BizException(404, "TASK_NOT_FOUND");
        if (task.getEndTime() != null && task.getEndTime().isAfter(LocalDateTime.now())) {
            throw new BizException(400, "TASK_NOT_ENDED");
        }
        List<CheckinRecordEntity> approved = checkinRecordMapper.selectList(
                Wrappers.<CheckinRecordEntity>lambdaQuery()
                        .eq(CheckinRecordEntity::getTaskId, taskId)
                        .eq(CheckinRecordEntity::getStatus, 1)
        );
        if (approved.isEmpty()) throw new BizException(404, "NO_APPROVED_RECORDS");

        Long winnerUserId = req == null ? null : req.getWinnerUserId();
        CheckinRecordEntity winner;
        if (winnerUserId != null) {
            winner = approved.stream()
                    .filter(r -> winnerUserId.equals(r.getUserId()))
                    .findFirst()
                    .orElse(null);
            if (winner == null) throw new BizException(404, "WINNER_NOT_IN_APPROVED_RECORDS");
        } else {
            winner = approved.get(ThreadLocalRandom.current().nextInt(approved.size()));
        }

        List<Long> pool = prizeGoodsPresentationService.orderedPrizeGoodsIds(task);
        Long selectedGoodsId = req == null ? null : req.getGoodsId();
        if (selectedGoodsId != null) {
            if (!pool.contains(selectedGoodsId)) {
                throw new BizException(400, "GOODS_NOT_IN_TASK_PRIZE_LIST");
            }
        } else {
            if (pool.isEmpty()) {
                throw new BizException(400, "PRIZE_GOODS_ID_NOT_SET");
            }
            selectedGoodsId = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        }

        OrderEntity order = new OrderEntity();
        order.setUserId(winner.getUserId());
        order.setType(1); // 1=中奖
        order.setGoodsId(selectedGoodsId);
        order.setTaskId(taskId);
        order.setStatus(0); // 0=待填写发货地址
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);
        Map<String, Object> result = new HashMap<>();
        result.put("winnerUserId", winner.getUserId());
        result.put("orderId", order.getId());
        result.put("taskId", taskId);
        result.put("goodsId", selectedGoodsId);
        result.put("winnerList", buildWinnerList(task));
        result.put("prizeGoods", markPrizeGoodsWithWinner(task,
                prizeGoodsPresentationService.prizeGoodsMapsByTasks(List.of(task)).getOrDefault(task.getId(), List.of())));
        return result;
    }

    private List<Map<String, Object>> buildWinnerList(CheckinTaskEntity task) {
        List<Long> approvedUserIds = approvedUserIds(task.getId());
        if (approvedUserIds.isEmpty()) {
            return List.of();
        }
        List<Long> prizeGoodsIds = prizeGoodsPresentationService.orderedPrizeGoodsIds(task);
        if (prizeGoodsIds.isEmpty()) {
            return List.of();
        }
        List<OrderEntity> winnerOrders = orderMapper.selectList(
                Wrappers.<OrderEntity>lambdaQuery()
                        .eq(OrderEntity::getType, 1)
                        .eq(OrderEntity::getTaskId, task.getId())
                        .orderByDesc(OrderEntity::getId)
        );
        if (winnerOrders.isEmpty()) {
            return List.of();
        }
        Map<Long, UserEntity> userMap = loadUsers(winnerOrders.stream().map(OrderEntity::getUserId).collect(Collectors.toSet()));
        Map<Long, GoodsEntity> goodsMap = loadGoods(winnerOrders.stream().map(OrderEntity::getGoodsId).collect(Collectors.toSet()));
        List<Map<String, Object>> winnerList = new ArrayList<>();
        for (OrderEntity order : winnerOrders) {
            UserEntity user = userMap.get(order.getUserId());
            GoodsEntity goods = goodsMap.get(order.getGoodsId());
            String winnerName = displayName(user, order.getUserId());
            String goodsName = goods == null ? ("商品" + order.getGoodsId()) : goods.getName();
            Map<String, Object> row = new HashMap<>();
            row.put("winnerUserId", order.getUserId());
            row.put("winnerName", winnerName);
            row.put("winnerAvatarUrl", user == null ? null : user.getAvatarUrl());
            row.put("goodsId", order.getGoodsId());
            row.put("goodsName", goodsName);
            row.put("orderId", order.getId());
            row.put("resultText", winnerName + "获得了" + goodsName);
            winnerList.add(row);
        }
        return winnerList;
    }

    private List<Map<String, Object>> markPrizeGoodsWithWinner(CheckinTaskEntity task, List<Map<String, Object>> prizeGoods) {
        List<Long> approvedUserIds = approvedUserIds(task.getId());
        if (approvedUserIds.isEmpty() || prizeGoods.isEmpty()) {
            return prizeGoods.stream().map(g -> {
                Map<String, Object> row = new HashMap<>(g);
                row.put("hasWinner", false);
                return row;
            }).toList();
        }
        List<Long> goodsIds = prizeGoods.stream()
                .map(m -> (Long) m.get("id"))
                .filter(id -> id != null)
                .toList();
        if (goodsIds.isEmpty()) {
            return prizeGoods;
        }
        List<OrderEntity> winnerOrders = orderMapper.selectList(
                Wrappers.<OrderEntity>lambdaQuery()
                        .eq(OrderEntity::getType, 1)
                        .eq(OrderEntity::getTaskId, task.getId())
                        .in(OrderEntity::getGoodsId, goodsIds)
                        .orderByDesc(OrderEntity::getId)
        );
        Map<Long, OrderEntity> winnerByGoods = new HashMap<>();
        for (OrderEntity o : winnerOrders) {
            winnerByGoods.putIfAbsent(o.getGoodsId(), o);
        }
        Map<Long, UserEntity> userMap = loadUsers(winnerByGoods.values().stream()
                .map(OrderEntity::getUserId).collect(Collectors.toSet()));
        List<Map<String, Object>> enriched = new ArrayList<>();
        for (Map<String, Object> g : prizeGoods) {
            Map<String, Object> row = new HashMap<>(g);
            Long goodsId = (Long) g.get("id");
            OrderEntity winner = goodsId == null ? null : winnerByGoods.get(goodsId);
            boolean hasWinner = winner != null;
            row.put("hasWinner", hasWinner);
            if (hasWinner) {
                UserEntity user = userMap.get(winner.getUserId());
                row.put("winnerUserId", winner.getUserId());
                row.put("winnerName", displayName(user, winner.getUserId()));
                row.put("winnerAvatarUrl", user == null ? null : user.getAvatarUrl());
                row.put("winnerOrderId", winner.getId());
            }
            enriched.add(row);
        }
        return enriched;
    }

    private List<Long> approvedUserIds(Long taskId) {
        return checkinRecordMapper.selectList(
                Wrappers.<CheckinRecordEntity>lambdaQuery()
                        .eq(CheckinRecordEntity::getTaskId, taskId)
                        .eq(CheckinRecordEntity::getStatus, 1)
        ).stream().map(CheckinRecordEntity::getUserId).distinct().toList();
    }

    private Map<Long, UserEntity> loadUsers(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userMapper.selectList(
                Wrappers.<UserEntity>lambdaQuery().in(UserEntity::getId, userIds)
        ).stream().collect(Collectors.toMap(UserEntity::getId, u -> u, (a, b) -> a));
    }

    private Map<Long, GoodsEntity> loadGoods(Set<Long> goodsIds) {
        if (goodsIds == null || goodsIds.isEmpty()) {
            return Map.of();
        }
        return goodsMapper.selectList(
                Wrappers.<GoodsEntity>lambdaQuery().in(GoodsEntity::getId, goodsIds)
        ).stream().collect(Collectors.toMap(GoodsEntity::getId, g -> g, (a, b) -> a));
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

