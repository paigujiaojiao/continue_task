package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.api.auth.dto.AdminProfileResponse;
import com.example.continuetask.api.auth.dto.AuthTokenResponse;
import com.example.continuetask.common.BizException;
import com.example.continuetask.persistence.entity.AdminUserEntity;
import com.example.continuetask.persistence.mapper.AdminUserMapper;
import com.example.continuetask.security.JwtProperties;
import com.example.continuetask.security.JwtService;
import com.example.continuetask.security.Roles;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AdminAuthService {
    private final AdminUserMapper adminUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;

    public AdminAuthService(
            AdminUserMapper adminUserMapper,
            PasswordEncoder passwordEncoder,
            JwtService jwtService,
            JwtProperties jwtProperties
    ) {
        this.adminUserMapper = adminUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
    }

    public AuthTokenResponse login(String username, String rawPassword) {
        AdminUserEntity admin = adminUserMapper.selectOne(
                Wrappers.<AdminUserEntity>lambdaQuery().eq(AdminUserEntity::getUsername, username)
        );
        if (admin == null || admin.getEnabled() == null || admin.getEnabled() != 1) {
            throw new BizException(401, "INVALID_CREDENTIALS");
        }
        if (!passwordEncoder.matches(rawPassword, admin.getPasswordHash())) {
            throw new BizException(401, "INVALID_CREDENTIALS");
        }
        String token = jwtService.createToken(admin.getId(), Roles.ADMIN);
        return new AuthTokenResponse(token, jwtProperties.getExpirationSeconds(), null, admin.getId());
    }

    public AdminProfileResponse currentProfile(long adminId) {
        AdminUserEntity e = adminUserMapper.selectById(adminId);
        if (e == null) {
            throw new BizException(404, "ADMIN_NOT_FOUND");
        }
        return AdminProfileResponse.from(e);
    }

    /**
     * 注册管理员：若库中尚无任何管理员，允许匿名注册第一个账号；否则必须由已登录管理员（ADMIN JWT）调用。
     */
    public long register(String username, String rawPassword) {
        assertAllowedToRegisterAdmin();
        long count = adminUserMapper.selectCount(
                Wrappers.<AdminUserEntity>lambdaQuery().eq(AdminUserEntity::getUsername, username)
        );
        if (count > 0) {
            throw new BizException(409, "USERNAME_EXISTS");
        }
        AdminUserEntity e = new AdminUserEntity();
        e.setUsername(username);
        e.setPasswordHash(passwordEncoder.encode(rawPassword));
        e.setEnabled(1);
        adminUserMapper.insert(e);
        Long id = e.getId();
        if (id == null) {
            AdminUserEntity loaded = adminUserMapper.selectOne(
                    Wrappers.<AdminUserEntity>lambdaQuery().eq(AdminUserEntity::getUsername, username)
            );
            if (loaded == null || loaded.getId() == null) {
                throw new BizException(500, "REGISTER_ID_NOT_GENERATED");
            }
            return loaded.getId();
        }
        return id;
    }

    private void assertAllowedToRegisterAdmin() {
        long total = adminUserMapper.selectCount(null);
        if (total == 0) {
            return;
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            throw new BizException(403, "REQUIRES_ADMIN_TOKEN");
        }
        boolean isAdmin = auth.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isAdmin) {
            throw new BizException(403, "REQUIRES_ADMIN_TOKEN");
        }
    }
}
