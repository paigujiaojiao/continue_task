package com.example.continuetask.api.admin.goods;

import com.example.continuetask.api.admin.goods.dto.SaveGoodsRequest;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.service.AdminGoodsService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/goods")
public class AdminGoodsController {
    private final AdminGoodsService adminGoodsService;

    public AdminGoodsController(AdminGoodsService adminGoodsService) {
        this.adminGoodsService = adminGoodsService;
    }

    /**
     * 分页查询礼品列表。筛选均为可选：name 模糊匹配；onSale 0/1；积分价、库存闭区间。
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Integer onSale,
            @RequestParam(required = false) Integer minPointsPrice,
            @RequestParam(required = false) Integer maxPointsPrice,
            @RequestParam(required = false) Integer minStock,
            @RequestParam(required = false) Integer maxStock
    ) {
        return ApiResponse.success(adminGoodsService.listPage(
                pageNum, pageSize, name, onSale, minPointsPrice, maxPointsPrice, minStock, maxStock
        ));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> save(@Valid @RequestBody SaveGoodsRequest req) {
        Long id = adminGoodsService.save(req);
        return ApiResponse.success(Map.of("goodsId", id));
    }

    /**
     * 下架礼品（用户端列表与兑换均不可见）。
     */
    @PostMapping("/{id}/offline")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> offline(@PathVariable("id") Long id) {
        adminGoodsService.offline(id);
        return ApiResponse.success(null);
    }

    /**
     * 重新上架礼品。
     */
    @PostMapping("/{id}/online")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> online(@PathVariable("id") Long id) {
        adminGoodsService.online(id);
        return ApiResponse.success(null);
    }
}

