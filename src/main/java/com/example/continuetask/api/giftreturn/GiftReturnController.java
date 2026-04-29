package com.example.continuetask.api.giftreturn;

import com.example.continuetask.api.giftreturn.dto.GiftReturnPostListItem;
import com.example.continuetask.api.giftreturn.dto.ReturnEntryResponse;
import com.example.continuetask.api.giftreturn.dto.ReturnLikeRequest;
import com.example.continuetask.api.giftreturn.dto.ReturnSubmitRequest;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.GiftReturnService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mp/return")
public class GiftReturnController {
    private final GiftReturnService giftReturnService;
    private final SecurityUtil securityUtil;

    public GiftReturnController(GiftReturnService giftReturnService, SecurityUtil securityUtil) {
        this.giftReturnService = giftReturnService;
        this.securityUtil = securityUtil;
    }

    /**
     * 返图入口校验：订单必须已完成（3），否则返回 allowed=false
     */
    @GetMapping("/entry")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<ReturnEntryResponse> entry(@RequestParam("orderId") Long orderId) {
        Long userId = securityUtil.currentUserId();
        return ApiResponse.success(giftReturnService.entry(userId, orderId));
    }

    /**
     * 发布/更新返图动态
     */
    @PostMapping("/submit")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Object> submit(@Valid @RequestBody ReturnSubmitRequest req) {
        Long userId = securityUtil.currentUserId();
        Long postId = giftReturnService.submit(userId, req);
        return ApiResponse.success(java.util.Map.of("postId", postId));
    }

    /**
     * 动态广场：返回所有返图动态（分页）
     */
    @GetMapping("/list")
    public ApiResponse<PageResponse<GiftReturnPostListItem>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        Long userId = securityUtil.currentUserIdOrNull();
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<GiftReturnPostListItem> page =
                giftReturnService.list(pageNum, pageSize, userId);
        PageResponse<GiftReturnPostListItem> resp = new PageResponse<>(page.getTotal(), pageNum, pageSize, page.getRecords());
        return ApiResponse.success(resp);
    }

    /**
     * 点赞/取消点赞（action 可选：1=like,0=unlike；不传则 toggle）
     */
    @PostMapping("/like")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Object> like(@Valid @RequestBody ReturnLikeRequest req) {
        Long userId = securityUtil.currentUserId();
        int likeCount = giftReturnService.likeToggle(userId, req);
        return ApiResponse.success(java.util.Map.of("likeCount", likeCount));
    }
}
