package com.example.continuetask.api.oss;

import com.example.continuetask.oss.dto.OssPolicyResponse;
import com.example.continuetask.common.ApiResponse;
import com.example.continuetask.oss.OssPolicyService;
import jakarta.validation.constraints.NotBlank;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping({"/api/mp/oss", "/api/admin/oss"})
public class OssPolicyController {
    private final OssPolicyService ossPolicyService;

    public OssPolicyController(OssPolicyService ossPolicyService) {
        this.ossPolicyService = ossPolicyService;
    }

    /**
     * 返回 policy + signature + 表单字段，用于浏览器/小程序直传 OSS。
     * 小程序使用 {@code /api/mp/oss/policy}；管理端使用 {@code /api/admin/oss/policy}（需 ADMIN 登录）。
     */
    @GetMapping("/policy")
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ApiResponse<OssPolicyResponse> policy(
            @RequestParam("fileName") @NotBlank String fileName,
            @RequestParam(value = "dir", required = false) String dir
    ) {
        OssPolicyResponse resp = ossPolicyService.generatePolicy(fileName, dir);
        return ApiResponse.success(resp);
    }
}

