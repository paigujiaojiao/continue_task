package com.example.continuetask.api.order;

import com.example.continuetask.api.order.dto.ConfirmReceivedRequest;
import com.example.continuetask.api.order.dto.MpOrderListItem;
import com.example.continuetask.api.order.dto.UpdateAddressRequest;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mp/order")
public class OrderController {
    private final OrderService orderService;
    private final SecurityUtil securityUtil;

    public OrderController(OrderService orderService, SecurityUtil securityUtil) {
        this.orderService = orderService;
        this.securityUtil = securityUtil;
    }

    /**
     * 当前用户全部订单分页列表；可选按订单状态筛选。
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<PageResponse<MpOrderListItem>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status
    ) {
        return ApiResponse.success(orderService.listMyOrders(securityUtil.currentUserId(), pageNum, pageSize, status));
    }

    /**
     * 当前用户是否存在待填写地址订单（积分兑换/中奖订单都包含）。
     */
    @GetMapping("/has-pending-address")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Boolean> hasPendingAddress() {
        return ApiResponse.success(orderService.hasPendingAddressOrder(securityUtil.currentUserId()));
    }

    @PostMapping("/update-address")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Void> updateAddress(@Valid @RequestBody UpdateAddressRequest req) {
        orderService.updateAddress(securityUtil.currentUserId(), req);
        return ApiResponse.success(null);
    }

    @PostMapping("/confirm-received")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Void> confirmReceived(@Valid @RequestBody ConfirmReceivedRequest req) {
        orderService.confirmReceived(securityUtil.currentUserId(), req);
        return ApiResponse.success(null);
    }
}

