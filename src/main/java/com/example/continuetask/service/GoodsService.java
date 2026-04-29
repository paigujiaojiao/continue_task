package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.common.BizException;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.entity.OrderEntity;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.GoodsMapper;
import com.example.continuetask.persistence.mapper.OrderMapper;
import com.example.continuetask.persistence.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class GoodsService {
    private final UserMapper userMapper;
    private final GoodsMapper goodsMapper;
    private final OrderMapper orderMapper;

    public GoodsService(UserMapper userMapper, GoodsMapper goodsMapper, OrderMapper orderMapper) {
        this.userMapper = userMapper;
        this.goodsMapper = goodsMapper;
        this.orderMapper = orderMapper;
    }

    /**
     * 积分兑换礼品（核心：行锁库存 + 不为负校验）
     */
    @Transactional
    public Long exchange(Long userId, Long goodsId) {
        if (userId == null || goodsId == null) {
            throw new BizException(400, "INVALID_PARAM");
        }

        UserEntity user = userMapper.selectByIdForUpdate(userId);
        if (user == null) {
            throw new BizException(404, "USER_NOT_FOUND");
        }

        GoodsEntity goods = goodsMapper.selectByIdForUpdate(goodsId);
        if (goods == null) {
            throw new BizException(404, "GOODS_NOT_FOUND");
        }
        if (goods.getOnSale() == null || goods.getOnSale() != 1) {
            throw new BizException(409, "GOODS_OFFLINE");
        }

        Integer stock = goods.getStock();
        if (stock == null || stock <= 0) {
            throw new BizException(409, "GOODS_SOLD_OUT");
        }

        Integer pointsPrice = goods.getPointsPrice();
        if (pointsPrice == null || pointsPrice <= 0) {
            throw new BizException(400, "INVALID_POINTS_PRICE");
        }

        Integer userPoints = user.getTotalPoints();
        if (userPoints == null) {
            userPoints = 0;
        }
        if (userPoints < pointsPrice) {
            throw new BizException(409, "INSUFFICIENT_POINTS");
        }

        // 扣库存
        goods.setStock(stock - 1);
        goodsMapper.updateById(goods);

        // 扣积分
        user.setTotalPoints(userPoints - pointsPrice);
        userMapper.updateById(user);

        // 生成订单：0=待填写发货地址
        OrderEntity order = new OrderEntity();
        order.setUserId(userId);
        order.setType(0); // 0=积分兑换
        order.setGoodsId(goodsId);
        order.setStatus(0); // 0=待填写发货地址
        order.setCreateTime(LocalDateTime.now());
        orderMapper.insert(order);

        return order.getId();
    }

    /**
     * 用户端：仅上架礼品，分页；可选名称模糊筛选。
     */
    public PageResponse<Map<String, Object>> listGoodsPage(int pageNum, int pageSize, String name) {
        int pn = Math.max(1, pageNum);
        int ps = Math.min(100, Math.max(1, pageSize));
        LambdaQueryWrapper<GoodsEntity> countW = Wrappers.<GoodsEntity>lambdaQuery().eq(GoodsEntity::getOnSale, 1);
        if (StringUtils.hasText(name)) {
            countW.like(GoodsEntity::getName, name.trim());
        }
        long total = goodsMapper.selectCount(countW);

        LambdaQueryWrapper<GoodsEntity> w = Wrappers.<GoodsEntity>lambdaQuery().eq(GoodsEntity::getOnSale, 1);
        if (StringUtils.hasText(name)) {
            w.like(GoodsEntity::getName, name.trim());
        }
        w.orderByAsc(GoodsEntity::getPointsPrice).orderByDesc(GoodsEntity::getId);
        w.last("LIMIT " + ps + " OFFSET " + (long) (pn - 1) * ps);
        List<GoodsEntity> records = goodsMapper.selectList(w);
        List<Map<String, Object>> list = records.stream().map(g -> {
            Map<String, Object> m = new HashMap<>();
            m.put("id", g.getId());
            m.put("name", g.getName());
            m.put("image", g.getImage());
            m.put("pointsPrice", g.getPointsPrice());
            m.put("stock", g.getStock());
            m.put("description", g.getDescription());
            return m;
        }).collect(Collectors.toList());
        return new PageResponse<>(total, pn, ps, list);
    }
}

