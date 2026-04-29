package com.example.continuetask.api.admin.task;

import com.example.continuetask.api.admin.task.dto.SaveTaskRequest;
import com.example.continuetask.api.admin.task.dto.DrawTaskRequest;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.service.AdminTaskService;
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
@RequestMapping("/api/admin/tasks")
public class AdminTaskController {
    private final AdminTaskService adminTaskService;

    public AdminTaskController(AdminTaskService adminTaskService) {
        this.adminTaskService = adminTaskService;
    }

    /**
     * 全部打卡任务分页列表；可选按任务状态筛选（0=关闭，1=发布）。
     */
    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<Map<String, Object>>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status
    ) {
        return ApiResponse.success(adminTaskService.listAllTasks(pageNum, pageSize, status));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> save(@Valid @RequestBody SaveTaskRequest req) {
        Long id = adminTaskService.saveTask(req);
        return ApiResponse.success(Map.of("taskId", id));
    }

    @PostMapping("/{id}/draw")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Map<String, Object>> draw(
            @PathVariable("id") Long id,
            @RequestBody(required = false) DrawTaskRequest req
    ) {
        return ApiResponse.success(adminTaskService.draw(id, req));
    }
}

