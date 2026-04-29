package com.example.continuetask.api.admin.checkin;

import com.example.continuetask.api.admin.checkin.dto.AuditCheckinRequest;
import com.example.continuetask.api.admin.checkin.dto.CheckinRecordListItem;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.service.CheckinAdminService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/checkin")
public class AdminCheckinController {
    private final CheckinAdminService checkinAdminService;

    public AdminCheckinController(CheckinAdminService checkinAdminService) {
        this.checkinAdminService = checkinAdminService;
    }

    @PostMapping("/audit")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<Void> audit(@Valid @RequestBody AuditCheckinRequest request) {
        checkinAdminService.audit(request.getRecordId(), request.getStatus(), request.getRejectReason());
        return ApiResponse.success(null);
    }

    @GetMapping("/list")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<CheckinRecordListItem>> list(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        PageResponse<CheckinRecordListItem> page = checkinAdminService.listPending(pageNum, pageSize);
        return ApiResponse.success(page);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<PageResponse<CheckinRecordListItem>> all(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long taskId
    ) {
        return ApiResponse.success(checkinAdminService.listAll(pageNum, pageSize, status, taskId));
    }
}

