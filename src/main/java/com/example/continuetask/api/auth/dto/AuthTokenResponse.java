package com.example.continuetask.api.auth.dto;

/**
 * 登录成功返回的访问令牌。小程序登录填充 userId；管理端登录填充 adminId。
 */
public record AuthTokenResponse(
        String accessToken,
        long expiresInSeconds,
        Long userId,
        Long adminId
) {
}
