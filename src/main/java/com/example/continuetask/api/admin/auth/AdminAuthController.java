package com.example.continuetask.api.admin.auth;

import com.example.continuetask.api.auth.dto.AdminLoginRequest;
import com.example.continuetask.api.auth.dto.AdminProfileResponse;
import com.example.continuetask.api.auth.dto.AdminRegisterRequest;
import com.example.continuetask.api.auth.dto.AuthTokenResponse;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.AdminAuthService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/auth")
public class AdminAuthController {
    private final AdminAuthService adminAuthService;
    private final SecurityUtil securityUtil;

    public AdminAuthController(AdminAuthService adminAuthService, SecurityUtil securityUtil) {
        this.adminAuthService = adminAuthService;
        this.securityUtil = securityUtil;
    }

    /**
     * 根据当前 JWT（ADMIN）获取管理员信息（不含密码）。
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<AdminProfileResponse> me() {
        return ApiResponse.success(adminAuthService.currentProfile(securityUtil.currentUserId()));
    }

    /**
     * 管理后台登录，返回 JWT（role=ADMIN）。
     */
    @PostMapping("/login")
    public ApiResponse<AuthTokenResponse> login(@Valid @RequestBody AdminLoginRequest req) {
        return ApiResponse.success(adminAuthService.login(req.getUsername(), req.getPassword()));
    }

    /**
     * 注册管理员：库中无管理员时可匿名创建第一个账号；已有管理员时必须携带 ADMIN 的 JWT。
     */
    @PostMapping("/register")
    public ApiResponse<Map<String, Long>> register(@Valid @RequestBody AdminRegisterRequest req) {
        long adminId = adminAuthService.register(req.getUsername(), req.getPassword());
        return ApiResponse.success(Map.of("adminId", adminId));
    }
}
