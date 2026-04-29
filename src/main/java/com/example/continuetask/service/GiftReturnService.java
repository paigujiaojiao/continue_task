package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.continuetask.api.giftreturn.dto.GiftReturnPostListItem;
import com.example.continuetask.api.giftreturn.dto.ReturnEntryResponse;
import com.example.continuetask.api.giftreturn.dto.ReturnLikeRequest;
import com.example.continuetask.api.giftreturn.dto.ReturnSubmitRequest;
import com.example.continuetask.common.BizException;
import com.example.continuetask.persistence.entity.GiftReturnLikeEntity;
import com.example.continuetask.persistence.entity.GiftReturnPostEntity;
import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.entity.OrderEntity;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.GiftReturnLikeMapper;
import com.example.continuetask.persistence.mapper.GiftReturnPostMapper;
import com.example.continuetask.persistence.mapper.GoodsMapper;
import com.example.continuetask.persistence.mapper.OrderMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GiftReturnService {
    private final OrderMapper orderMapper;
    private final GiftReturnPostMapper postMapper;
    private final GiftReturnLikeMapper likeMapper;
    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;

    public GiftReturnService(OrderMapper orderMapper,
                              GiftReturnPostMapper postMapper,
                              GiftReturnLikeMapper likeMapper,
                              UserMapper userMapper,
                              GoodsMapper goodsMapper) {
        this.orderMapper = orderMapper;
        this.postMapper = postMapper;
        this.likeMapper = likeMapper;
        this.userMapper = userMapper;
        this.goodsMapper = goodsMapper;
    }

    @Transactional
    public Long submit(Long userId, ReturnSubmitRequest req) {
        if (req.getOrderId() == null || req.getImageUrl() == null || req.getImageUrl().isBlank()) {
            throw new BizException(400, "INVALID_PARAM");
        }

        OrderEntity order = orderMapper.selectById(req.getOrderId());
        if (order == null) throw new BizException(404, "ORDER_NOT_FOUND");
        if (!order.getUserId().equals(userId)) throw new BizException(403, "NO_PERMISSION");
        // 必须是已完成（3）
        if (order.getStatus() == null || order.getStatus() != 3) {
            throw new BizException(400, "ORDER_NOT_COMPLETED");
        }

        Long goodsId = req.getGoodsId();
        if (goodsId == null) goodsId = order.getGoodsId();
        if (goodsId == null) throw new BizException(400, "GOODS_NOT_FOUND_FOR_ORDER");

        GiftReturnPostEntity exist = postMapper.selectByOrderId(order.getId());
        if (exist == null) {
            GiftReturnPostEntity post = new GiftReturnPostEntity();
            post.setOrderId(order.getId());
            post.setUserId(userId);
            post.setGoodsId(goodsId);
            post.setImageUrl(req.getImageUrl());
            post.setContent(req.getContent());
            post.setCreateTime(LocalDateTime.now());
            postMapper.insert(post);
            return post.getId();
        }

        // 更新：返图允许覆盖
        postMapper.updateByOrderId(order.getId(), goodsId, req.getImageUrl(), req.getContent());
        return exist.getId();
    }

    public ReturnEntryResponse entry(Long userId, Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) throw new BizException(404, "ORDER_NOT_FOUND");
        if (!order.getUserId().equals(userId)) throw new BizException(403, "NO_PERMISSION");

        boolean allowed = order.getStatus() != null && order.getStatus() == 3;
        if (!allowed) {
            ReturnEntryResponse resp = new ReturnEntryResponse();
            resp.setAllowed(false);
            resp.setPostId(null);
            return resp;
        }

        GiftReturnPostEntity exist = postMapper.selectByOrderId(orderId);
        ReturnEntryResponse resp = new ReturnEntryResponse();
        resp.setAllowed(true);
        resp.setPostId(exist == null ? null : exist.getId());
        return resp;
    }

    public Page<GiftReturnPostListItem> list(int pageNum, int pageSize, Long currentUserId) {
        int safePageNum = pageNum <= 0 ? 1 : pageNum;
        int safePageSize = pageSize <= 0 ? 10 : Math.min(pageSize, 50);

        Page<GiftReturnPostEntity> page = new Page<>(safePageNum, safePageSize);
        LambdaQueryWrapper<GiftReturnPostEntity> qw = Wrappers.<GiftReturnPostEntity>lambdaQuery()
                .orderByDesc(GiftReturnPostEntity::getCreateTime);
        postMapper.selectPage(page, qw);

        List<GiftReturnPostEntity> posts = page.getRecords();
        List<Long> postIds = posts.stream().map(GiftReturnPostEntity::getId).collect(Collectors.toList());

        // 点赞计数：取出本页所有点赞记录并在内存里聚合
        Map<Long, Integer> likeCountMap = new HashMap<>();
        if (!postIds.isEmpty()) {
            List<GiftReturnLikeEntity> likes = likeMapper.selectList(
                    Wrappers.<GiftReturnLikeEntity>lambdaQuery().in(GiftReturnLikeEntity::getPostId, postIds)
            );
            for (GiftReturnLikeEntity l : likes) {
                likeCountMap.merge(l.getPostId(), 1, Integer::sum);
            }
        }

        Set<Long> myLikedPostIds = new HashSet<>();
        if (currentUserId != null && !postIds.isEmpty()) {
            List<GiftReturnLikeEntity> myLikes = likeMapper.selectList(
                    Wrappers.<GiftReturnLikeEntity>lambdaQuery()
                            .eq(GiftReturnLikeEntity::getUserId, currentUserId)
                            .in(GiftReturnLikeEntity::getPostId, postIds)
            );
            myLikedPostIds = myLikes.stream().map(GiftReturnLikeEntity::getPostId).collect(Collectors.toSet());
        }

        List<Long> userIds = posts.stream().map(GiftReturnPostEntity::getUserId).distinct().toList();
        Map<Long, UserEntity> userMap;
        if (userIds.isEmpty()) {
            userMap = Map.of();
        } else {
            userMap = userMapper.selectList(
                    Wrappers.<UserEntity>lambdaQuery().in(UserEntity::getId, userIds)
            ).stream().collect(Collectors.toMap(UserEntity::getId, u -> u, (a, b) -> a));
        }
        List<Long> goodsIds = posts.stream().map(GiftReturnPostEntity::getGoodsId).distinct().toList();
        Map<Long, GoodsEntity> goodsMap;
        if (goodsIds.isEmpty()) {
            goodsMap = Map.of();
        } else {
            goodsMap = goodsMapper.selectList(
                    Wrappers.<GoodsEntity>lambdaQuery().in(GoodsEntity::getId, goodsIds)
            ).stream().collect(Collectors.toMap(GoodsEntity::getId, g -> g, (a, b) -> a));
        }

        List<GiftReturnPostListItem> items = new ArrayList<>();
        for (GiftReturnPostEntity p : posts) {
            GiftReturnPostListItem item = new GiftReturnPostListItem();
            item.setPostId(p.getId());
            item.setUserId(p.getUserId());
            UserEntity user = userMap.get(p.getUserId());
            item.setXhsName(user == null ? null : user.getXhsName());
            item.setAvatarUrl(user == null ? null : user.getAvatarUrl());
            item.setGoodsId(p.getGoodsId());
            GoodsEntity goods = goodsMap.get(p.getGoodsId());
            item.setGoodsName(goods == null ? null : goods.getName());
            item.setImageUrl(p.getImageUrl());
            item.setContent(p.getContent());
            item.setCreateTime(p.getCreateTime());
            item.setLikeCount(likeCountMap.getOrDefault(p.getId(), 0));
            item.setLiked(myLikedPostIds.contains(p.getId()));
            items.add(item);
        }

        // 将 Page<GiftReturnPostListItem> 用 Page 的字段承载
        Page<GiftReturnPostListItem> resp = new Page<>(safePageNum, safePageSize);
        resp.setTotal(page.getTotal());
        resp.setRecords(items);
        return resp;
    }

    @Transactional
    public int likeToggle(Long userId, ReturnLikeRequest req) {
        if (req.getPostId() == null) throw new BizException(400, "INVALID_PARAM");

        long count = likeMapper.countByPostIdAndUserId(req.getPostId(), userId);
        boolean alreadyLiked = count > 0;

        Integer action = req.getAction();
        if (action == null) {
            // toggle
            if (alreadyLiked) {
                likeMapper.delete(Wrappers.<GiftReturnLikeEntity>lambdaQuery()
                        .eq(GiftReturnLikeEntity::getPostId, req.getPostId())
                        .eq(GiftReturnLikeEntity::getUserId, userId));
            } else {
                GiftReturnLikeEntity like = new GiftReturnLikeEntity();
                like.setPostId(req.getPostId());
                like.setUserId(userId);
                like.setCreateTime(LocalDateTime.now());
                likeMapper.insert(like);
            }
        } else {
            // 1=like,0=unlike
            boolean wantLike = action == 1;
            if (wantLike && !alreadyLiked) {
                GiftReturnLikeEntity like = new GiftReturnLikeEntity();
                like.setPostId(req.getPostId());
                like.setUserId(userId);
                like.setCreateTime(LocalDateTime.now());
                likeMapper.insert(like);
            } else if (!wantLike && alreadyLiked) {
                likeMapper.delete(Wrappers.<GiftReturnLikeEntity>lambdaQuery()
                        .eq(GiftReturnLikeEntity::getPostId, req.getPostId())
                        .eq(GiftReturnLikeEntity::getUserId, userId));
            }
        }

        return likeMapper.countByPostId(req.getPostId());
    }

    // likeCount 逻辑由 likeToggle/列表查询完成
}

