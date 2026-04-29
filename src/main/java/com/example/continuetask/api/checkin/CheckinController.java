package com.example.continuetask.api.checkin;

import com.example.continuetask.api.checkin.dto.CheckinSubmitRequest;
import com.example.continuetask.api.checkin.dto.MyCheckinRecordItem;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.common.PageResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.CheckinService;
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
@RequestMapping("/api/mp/checkin")
public class CheckinController {
    private final CheckinService checkinService;
    private final SecurityUtil securityUtil;

    public CheckinController(CheckinService checkinService, SecurityUtil securityUtil) {
        this.checkinService = checkinService;
        this.securityUtil = securityUtil;
    }

    @PostMapping("/submit")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Map<String, Object>> submit(@Valid @RequestBody CheckinSubmitRequest req) {
        Long id = checkinService.submit(securityUtil.currentUserId(), req);
        return ApiResponse.success(Map.of("recordId", id));
    }

    @GetMapping("/my-records")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<PageResponse<MyCheckinRecordItem>> myRecords(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize
    ) {
        return ApiResponse.success(checkinService.myRecords(securityUtil.currentUserId(), pageNum, pageSize));
    }
}

