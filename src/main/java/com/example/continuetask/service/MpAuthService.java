package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.api.auth.dto.AuthTokenResponse;
import com.example.continuetask.common.BizException;
import com.example.continuetask.config.DevUserPasswordLoginProperties;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.UserMapper;
import com.example.continuetask.security.JwtProperties;
import com.example.continuetask.security.JwtService;
import com.example.continuetask.security.Roles;
import com.example.continuetask.wx.WxMiniAppService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.concurrent.ThreadLocalRandom;

@Service
public class MpAuthService {
    private final WxMiniAppService wxMiniAppService;
    private final UserMapper userMapper;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;
    private final DevUserPasswordLoginProperties devUserPasswordLoginProperties;

    public MpAuthService(
            WxMiniAppService wxMiniAppService,
            UserMapper userMapper,
            JwtService jwtService,
            JwtProperties jwtProperties,
            PasswordEncoder passwordEncoder,
            DevUserPasswordLoginProperties devUserPasswordLoginProperties
    ) {
        this.wxMiniAppService = wxMiniAppService;
        this.userMapper = userMapper;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.passwordEncoder = passwordEncoder;
        this.devUserPasswordLoginProperties = devUserPasswordLoginProperties;
    }

    @Transactional
    public AuthTokenResponse login(String jsCode) {
        String openid = wxMiniAppService.codeToOpenid(jsCode);
        UserEntity user = userMapper.selectOne(
                Wrappers.<UserEntity>lambdaQuery().eq(UserEntity::getOpenid, openid)
        );
        if (user == null) {
            user = new UserEntity();
            user.setOpenid(openid);
            user.setXhsName(generateUniqueEightDigitXhsName());
            user.setTotalPoints(0);
            user.setContinuousDays(0);
            user.setMaxContinuousDays(0);
            userMapper.insert(user);
        } else if (!StringUtils.hasText(user.getXhsName())) {
            user.setXhsName(generateUniqueEightDigitXhsName());
            userMapper.updateById(user);
        }
        String token = jwtService.createToken(user.getId(), Roles.USER);
        return new AuthTokenResponse(token, jwtProperties.getExpirationSeconds(), user.getId(), null);
    }

    /**
     * 集成测试用：账密登录为 USER 角色。需开启 {@code app.dev-user-password-login.enabled}。
     */
    public AuthTokenResponse loginByPassword(String username, String rawPassword) {
        if (!devUserPasswordLoginProperties.isEnabled()) {
            throw new BizException(403, "DEV_PASSWORD_LOGIN_DISABLED");
        }
        UserEntity user = userMapper.selectOne(
                Wrappers.<UserEntity>lambdaQuery().eq(UserEntity::getUsername, username)
        );
        if (user == null || !StringUtils.hasText(user.getPasswordHash())) {
            throw new BizException(401, "INVALID_CREDENTIALS");
        }
        if (!passwordEncoder.matches(rawPassword, user.getPasswordHash())) {
            throw new BizException(401, "INVALID_CREDENTIALS");
        }
        String token = jwtService.createToken(user.getId(), Roles.USER);
        return new AuthTokenResponse(token, jwtProperties.getExpirationSeconds(), user.getId(), null);
    }

    private String generateUniqueEightDigitXhsName() {
        for (int i = 0; i < 10; i++) {
            String candidate = String.format("%08d", ThreadLocalRandom.current().nextInt(100_000_000));
            long count = userMapper.selectCount(
                    Wrappers.<UserEntity>lambdaQuery().eq(UserEntity::getXhsName, candidate)
            );
            if (count == 0) {
                return candidate;
            }
        }
        throw new BizException(500, "GEN_XHS_NAME_FAILED");
    }
}
