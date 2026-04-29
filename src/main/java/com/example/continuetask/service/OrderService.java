package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.continuetask.api.order.dto.ConfirmReceivedRequest;
import com.example.continuetask.api.order.dto.MpOrderListItem;
import com.example.continuetask.api.order.dto.UpdateAddressRequest;
import com.example.continuetask.common.BizException;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.GoodsEntity;
import com.example.continuetask.persistence.entity.OrderEntity;
import com.example.continuetask.persistence.mapper.GoodsMapper;
import com.example.continuetask.persistence.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class OrderService {
    private final OrderMapper orderMapper;
    private final GoodsMapper goodsMapper;

    public OrderService(OrderMapper orderMapper, GoodsMapper goodsMapper) {
        this.orderMapper = orderMapper;
        this.goodsMapper = goodsMapper;
    }

    public PageResponse<MpOrderListItem> listMyOrders(Long userId, int pageNum, int pageSize, Integer status) {
        int pn = Math.max(1, pageNum);
        int ps = Math.min(100, Math.max(1, pageSize));
        Page<OrderEntity> page = new Page<>(pn, ps);
        var w = Wrappers.<OrderEntity>lambdaQuery()
                .eq(OrderEntity::getUserId, userId)
                .orderByDesc(OrderEntity::getId);
        if (status != null) {
            w.eq(OrderEntity::getStatus, status);
        }
        orderMapper.selectPage(page, w);
        List<Long> goodsIds = page.getRecords().stream()
                .map(OrderEntity::getGoodsId)
                .distinct()
                .toList();
        Map<Long, GoodsEntity> goodsMap;
        if (goodsIds.isEmpty()) {
            goodsMap = Map.of();
        } else {
            goodsMap = goodsMapper.selectList(
                    Wrappers.<GoodsEntity>lambdaQuery().in(GoodsEntity::getId, goodsIds)
            ).stream().collect(Collectors.toMap(GoodsEntity::getId, g -> g, (a, b) -> a));
        }
        List<MpOrderListItem> list = page.getRecords().stream()
                .map(o -> MpOrderListItem.from(o, goodsMap.get(o.getGoodsId())))
                .toList();
        return new PageResponse<>(page.getTotal(), pn, ps, list);
    }

    public boolean hasPendingAddressOrder(Long userId) {
        Long cnt = orderMapper.selectCount(
                Wrappers.<OrderEntity>lambdaQuery()
                        .eq(OrderEntity::getUserId, userId)
                        .eq(OrderEntity::getStatus, 0)
        );
        return cnt != null && cnt > 0;
    }

    @Transactional
    public void updateAddress(Long userId, UpdateAddressRequest req) {
        OrderEntity order = orderMapper.selectById(req.getOrderId());
        if (order == null) throw new BizException(404, "ORDER_NOT_FOUND");
        if (!order.getUserId().equals(userId)) throw new BizException(403, "NO_PERMISSION");
        order.setReceiverName(req.getReceiverName());
        order.setReceiverPhone(req.getReceiverPhone());
        order.setReceiverAddress(req.getReceiverAddress());
        // 地址填写完成后进入待发货
        if (order.getStatus() != null && order.getStatus() == 0) {
            order.setStatus(1); // 1=待发货
        }
        orderMapper.updateById(order);
    }

    @Transactional
    public void confirmReceived(Long userId, ConfirmReceivedRequest req) {
        OrderEntity order = orderMapper.selectById(req.getOrderId());
        if (order == null) throw new BizException(404, "ORDER_NOT_FOUND");
        if (!order.getUserId().equals(userId)) throw new BizException(403, "NO_PERMISSION");
        if (order.getStatus() == null || order.getStatus() != 2) {
            throw new BizException(400, "ORDER_STATUS_INVALID");
        }
        order.setStatus(3); // 3=已完成
        orderMapper.updateById(order);
    }
}

