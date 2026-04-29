package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.persistence.entity.CheckinTaskEntity;
import com.example.continuetask.persistence.entity.CheckinTaskPrizeGoodsEntity;
import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.mapper.CheckinTaskPrizeGoodsMapper;
import com.example.continuetask.persistence.mapper.GoodsMapper;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PrizeGoodsPresentationService {
    private final CheckinTaskPrizeGoodsMapper checkinTaskPrizeGoodsMapper;
    private final GoodsMapper goodsMapper;

    public PrizeGoodsPresentationService(
            CheckinTaskPrizeGoodsMapper checkinTaskPrizeGoodsMapper,
            GoodsMapper goodsMapper
    ) {
        this.checkinTaskPrizeGoodsMapper = checkinTaskPrizeGoodsMapper;
        this.goodsMapper = goodsMapper;
    }

    /**
     * 每个任务对应的奖品完整信息列表（顺序与绑定一致）；无绑定时若仅有 legacy {@code prize_goods_id} 则退化为单条。
     */
    public Map<Long, List<Map<String, Object>>> prizeGoodsMapsByTasks(List<CheckinTaskEntity> tasks) {
        if (tasks.isEmpty()) {
            return Map.of();
        }
        List<Long> taskIds = tasks.stream().map(CheckinTaskEntity::getId).toList();
        List<CheckinTaskPrizeGoodsEntity> links = checkinTaskPrizeGoodsMapper.selectList(
                Wrappers.<CheckinTaskPrizeGoodsEntity>lambdaQuery()
                        .in(CheckinTaskPrizeGoodsEntity::getTaskId, taskIds)
                        .orderByAsc(CheckinTaskPrizeGoodsEntity::getTaskId)
                        .orderByAsc(CheckinTaskPrizeGoodsEntity::getSortOrder)
        );
        Map<Long, List<Long>> taskToGoodsIds = new LinkedHashMap<>();
        for (CheckinTaskPrizeGoodsEntity l : links) {
            taskToGoodsIds.computeIfAbsent(l.getTaskId(), k -> new ArrayList<>()).add(l.getGoodsId());
        }
        Map<Long, List<Long>> resolved = new HashMap<>();
        Set<Long> allGoodsIds = new HashSet<>();
        for (CheckinTaskEntity t : tasks) {
            List<Long> gids = new ArrayList<>(taskToGoodsIds.getOrDefault(t.getId(), List.of()));
            if (gids.isEmpty() && t.getPrizeGoodsId() != null) {
                gids = List.of(t.getPrizeGoodsId());
            }
            resolved.put(t.getId(), gids);
            allGoodsIds.addAll(gids);
        }
        Map<Long, GoodsEntity> byId = Map.of();
        if (!allGoodsIds.isEmpty()) {
            List<GoodsEntity> goodsList = goodsMapper.selectList(
                    Wrappers.<GoodsEntity>lambdaQuery().in(GoodsEntity::getId, allGoodsIds)
            );
            byId = goodsList.stream().collect(Collectors.toMap(GoodsEntity::getId, g -> g, (a, b) -> a));
        }
        Map<Long, List<Map<String, Object>>> out = new HashMap<>();
        for (CheckinTaskEntity t : tasks) {
            List<Map<String, Object>> maps = new ArrayList<>();
            for (Long gid : resolved.getOrDefault(t.getId(), List.of())) {
                GoodsEntity g = byId.get(gid);
                if (g != null) {
                    maps.add(GoodsViewMaps.full(g));
                }
            }
            out.put(t.getId(), maps);
        }
        return out;
    }

    /** 绑定表顺序；无记录时退回 {@code checkin_task.prize_goods_id}。 */
    public List<Long> orderedPrizeGoodsIds(CheckinTaskEntity task) {
        if (task == null || task.getId() == null) {
            return List.of();
        }
        List<CheckinTaskPrizeGoodsEntity> links = checkinTaskPrizeGoodsMapper.selectList(
                Wrappers.<CheckinTaskPrizeGoodsEntity>lambdaQuery()
                        .eq(CheckinTaskPrizeGoodsEntity::getTaskId, task.getId())
                        .orderByAsc(CheckinTaskPrizeGoodsEntity::getSortOrder)
        );
        List<Long> ids = links.stream().map(CheckinTaskPrizeGoodsEntity::getGoodsId).toList();
        if (ids.isEmpty() && task.getPrizeGoodsId() != null) {
            return List.of(task.getPrizeGoodsId());
        }
        return ids;
    }
}
