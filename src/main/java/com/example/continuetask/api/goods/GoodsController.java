package com.example.continuetask.api.goods;

import com.example.continuetask.api.goods.dto.GoodsExchangeRequest;
import com.example.continuetask.api.goods.dto.GoodsExchangeResponse;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.GoodsService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/mp/goods")
public class GoodsController {
    private final GoodsService goodsService;
    private final SecurityUtil securityUtil;

    public GoodsController(GoodsService goodsService, SecurityUtil securityUtil) {
        this.goodsService = goodsService;
        this.securityUtil = securityUtil;
    }

    /**
     * 分页礼品列表（仅上架）；可选 name 模糊筛选。
     */
    @GetMapping
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String name
    ) {
        return ApiResponse.success(goodsService.listGoodsPage(pageNum, pageSize, name));
    }

    @PostMapping("/exchange")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<GoodsExchangeResponse> exchange(@Valid @RequestBody GoodsExchangeRequest request) {
        Long userId = securityUtil.currentUserId();
        Long orderId = goodsService.exchange(userId, request.getGoodsId());
        return ApiResponse.success(new GoodsExchangeResponse(orderId, 0));
    }
}

