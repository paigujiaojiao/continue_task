package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.CheckinRecordMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class RankService {
    private final UserMapper userMapper;
    private final CheckinRecordMapper checkinRecordMapper;

    public RankService(UserMapper userMapper, CheckinRecordMapper checkinRecordMapper) {
        this.userMapper = userMapper;
        this.checkinRecordMapper = checkinRecordMapper;
    }

    public PageResponse<Map<String, Object>> topContinuous(String rankType, int pageNum, int pageSize) {
        int pn = Math.max(1, pageNum);
        int ps = Math.min(100, Math.max(1, pageSize));
        long offset = (long) (pn - 1) * ps;

        String type = rankType == null ? "total" : rankType.trim().toLowerCase();
        if ("week".equals(type) || "month".equals(type)) {
            LocalDateTime[] range = resolveRange(type);
            long total = checkinRecordMapper.countDistinctApprovedUsersBetween(range[0], range[1]);
            List<Map<String, Object>> rankRows = checkinRecordMapper.selectApprovedCountRankBetween(range[0], range[1], ps, offset);
            List<Long> userIds = rankRows.stream()
                    .map(m -> ((Number) m.get("userId")).longValue())
                    .toList();
            Map<Long, UserEntity> usersById = userIds.isEmpty() ? Map.of()
                    : userMapper.selectList(Wrappers.<UserEntity>lambdaQuery().in(UserEntity::getId, userIds)).stream()
                    .collect(Collectors.toMap(UserEntity::getId, u -> u, (a, b) -> a));
            List<Map<String, Object>> list = rankRows.stream().map(row -> {
                Long userId = ((Number) row.get("userId")).longValue();
                Integer score = ((Number) row.get("score")).intValue();
                UserEntity u = usersById.get(userId);
                return toRankRow(u, userId, score);
            }).toList();
            return new PageResponse<>(total, pn, ps, list);
        }

        long total = userMapper.selectCount(Wrappers.<UserEntity>lambdaQuery());
        List<UserEntity> users = userMapper.selectList(
                Wrappers.<UserEntity>lambdaQuery()
                        .orderByDesc(UserEntity::getContinuousDays)
                        .orderByAsc(UserEntity::getId)
                        .last("LIMIT " + ps + " OFFSET " + offset)
        );
        List<Map<String, Object>> list = users.stream().map(u -> toRankRow(u, u.getId(), u.getContinuousDays())).toList();
        return new PageResponse<>(total, pn, ps, list);
    }

    private static LocalDateTime[] resolveRange(String type) {
        LocalDate today = LocalDate.now();
        if ("month".equals(type)) {
            LocalDate monthStart = today.withDayOfMonth(1);
            LocalDate nextMonthStart = monthStart.plusMonths(1);
            return new LocalDateTime[]{monthStart.atStartOfDay(), nextMonthStart.atStartOfDay()};
        }
        LocalDate weekStart = today.with(DayOfWeek.MONDAY);
        LocalDate nextWeekStart = weekStart.plusWeeks(1);
        return new LocalDateTime[]{weekStart.atStartOfDay(), nextWeekStart.atStartOfDay()};
    }

    private Map<String, Object> toRankRow(UserEntity u, Long userId, Integer score) {
        Integer safeScore = score == null ? 0 : score;
        Map<String, Object> m = new HashMap<>();
        m.put("userId", userId);
        if (u != null) {
            m.put("username", u.getUsername());
            m.put("xhsAccount", u.getXhsAccount());
            m.put("xhsName", u.getXhsName());
            m.put("avatarUrl", u.getAvatarUrl());
            m.put("continuousDays", u.getContinuousDays());
            m.put("maxContinuousDays", u.getMaxContinuousDays());
        } else {
            m.put("username", null);
            m.put("xhsAccount", null);
            m.put("xhsName", null);
            m.put("avatarUrl", null);
            m.put("continuousDays", 0);
            m.put("maxContinuousDays", 0);
        }
        m.put("score", safeScore);
        return m;
    }
}

