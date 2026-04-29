package com.example.continuetask.api.mp.auth;

import com.example.continuetask.api.auth.dto.AuthTokenResponse;
import com.example.continuetask.api.auth.dto.MpLoginRequest;
import com.example.continuetask.api.mp.auth.dto.MpPasswordLoginRequest;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.service.MpAuthService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/mp/auth")
public class MpAuthController {
    private final MpAuthService mpAuthService;

    public MpAuthController(MpAuthService mpAuthService) {
        this.mpAuthService = mpAuthService;
    }

    /**
     * 小程序登录：传入 wx.login 获取的 code，首次自动注册并返回 JWT（role=USER）。
     */
    @PostMapping("/login")
    public ApiResponse<AuthTokenResponse> login(@Valid @RequestBody MpLoginRequest req) {
        return ApiResponse.success(mpAuthService.login(req.getCode()));
    }

    /**
     * 集成测试用账密登录（与微信无关）。需 {@code app.dev-user-password-login.enabled=true}。
     * 默认用户见 init.sql / migration：username=integration，密码 Test@123。
     */
    @PostMapping("/dev/login")
    public ApiResponse<AuthTokenResponse> devLogin(@Valid @RequestBody MpPasswordLoginRequest req) {
        return ApiResponse.success(mpAuthService.loginByPassword(req.getUsername(), req.getPassword()));
    }
}
