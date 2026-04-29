package com.example.continuetask.api.user;

import com.example.continuetask.api.user.dto.UserBindRequest;
import com.example.continuetask.api.user.dto.UserProfileResponse;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.security.SecurityUtil;
import com.example.continuetask.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/mp/user")
public class UserController {
    private final UserService userService;
    private final SecurityUtil securityUtil;

    public UserController(UserService userService, SecurityUtil securityUtil) {
        this.userService = userService;
        this.securityUtil = securityUtil;
    }

    /**
     * 根据当前 JWT（USER）获取小程序用户信息。
     */
    @GetMapping("/me")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<UserProfileResponse> me() {
        return ApiResponse.success(userService.getProfile(securityUtil.currentUserId()));
    }

    @PostMapping("/bind")
    @PreAuthorize("hasRole('USER')")
    public ApiResponse<Map<String, Object>> bind(@Valid @RequestBody UserBindRequest req) {
        Long userId = securityUtil.currentUserId();
        userService.bind(userId, req);
        return ApiResponse.success(Map.of("userId", userId));
    }
}

