package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.continuetask.api.admin.order.dto.DeliveryRequest;
import com.example.continuetask.api.admin.order.dto.OrderListItem;
import com.example.continuetask.common.BizException;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.persistence.entity.OrderEntity;
import com.example.continuetask.persistence.mapper.OrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdminOrderService {
    private final OrderMapper orderMapper;

    public AdminOrderService(OrderMapper orderMapper) {
        this.orderMapper = orderMapper;
    }

    public PageResponse<OrderListItem> listOrders(int pageNum, int pageSize, Integer status) {
        Page<OrderEntity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OrderEntity> w = Wrappers.lambdaQuery();
        if (status != null) {
            w.eq(OrderEntity::getStatus, status);
        }
        w.orderByDesc(OrderEntity::getId);
        orderMapper.selectPage(page, w);
        List<OrderListItem> list = page.getRecords().stream()
                .map(OrderListItem::from)
                .collect(Collectors.toList());
        return new PageResponse<>(page.getTotal(), pageNum, pageSize, list);
    }

    @Transactional
    public void delivery(DeliveryRequest req) {
        OrderEntity order = orderMapper.selectById(req.getOrderId());
        if (order == null) throw new BizException(404, "ORDER_NOT_FOUND");
        order.setTrackingNumber(req.getTrackingNumber());
        order.setStatus(2); // 2=已发货
        orderMapper.updateById(order);
    }
}

