package com.example.continuetask.api.task;

import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.TaskService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/mp/tasks")
public class TaskController {
    private final TaskService taskService;
    private final SecurityUtil securityUtil;

    public TaskController(TaskService taskService, SecurityUtil securityUtil) {
        this.taskService = taskService;
        this.securityUtil = securityUtil;
    }

    @GetMapping
    public ApiResponse<Map<String, Object>> list() {
        return ApiResponse.success(taskService.groupedTasks());
    }

    @GetMapping("/{id}")
    public ApiResponse<Map<String, Object>> detail(@PathVariable("id") Long id) {
        return ApiResponse.success(taskService.taskDetail(id, securityUtil.currentUserIdOrNull()));
    }

    /**
     * 任务获奖人信息（若尚未开奖则返回 hasWinner=false）。
     */
    @GetMapping("/{id}/winner")
    public ApiResponse<Map<String, Object>> winner(@PathVariable("id") Long id) {
        return ApiResponse.success(taskService.taskWinner(id));
    }
}

