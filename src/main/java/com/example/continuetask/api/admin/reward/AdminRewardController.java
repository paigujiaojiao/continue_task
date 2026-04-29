package com.example.continuetask.api.admin.reward;

import com.example.continuetask.api.admin.reward.dto.SaveRewardConfigsRequest;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.service.AdminRewardService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/reward-config")
public class AdminRewardController {
    private final AdminRewardService adminRewardService;

    public AdminRewardController(AdminRewardService adminRewardService) {
        this.adminRewardService = adminRewardService;
    }

    /**
     * 查询全部连续打卡奖励配置（按达标天数升序）。
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<List<Map<String, Object>>> list() {
        return ApiResponse.success(adminRewardService.listAll());
    }

    /**
     * 批量保存（按 thresholdDays 唯一：已存在则更新 rewardPoints）。
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> save(@Valid @RequestBody SaveRewardConfigsRequest req) {
        List<Long> ids = adminRewardService.saveBatch(req);
        return ApiResponse.success(Map.of("ids", ids, "count", ids.size()));
    }

    /**
     * 按主键删除一条连续打卡奖励配置。
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> delete(@PathVariable("id") Long id) {
        adminRewardService.deleteById(id);
        return ApiResponse.success(null);
    }
}

