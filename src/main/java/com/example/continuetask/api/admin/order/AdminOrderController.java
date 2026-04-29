package com.example.continuetask.api.admin.order;

import com.example.continuetask.api.admin.order.dto.DeliveryRequest;
import com.example.continuetask.api.admin.order.dto.OrderListItem;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.service.AdminOrderService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/orders")
public class AdminOrderController {
    private final AdminOrderService adminOrderService;

    public AdminOrderController(AdminOrderService adminOrderService) {
        this.adminOrderService = adminOrderService;
    }

    /**
     * 全部订单分页列表；可选按订单状态筛选。
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<OrderListItem>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status
    ) {
        return ApiResponse.success(adminOrderService.listOrders(pageNum, pageSize, status));
    }

    @PostMapping("/delivery")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delivery(@Valid @RequestBody DeliveryRequest req) {
        adminOrderService.delivery(req);
        return ApiResponse.success(null);
    }
}

