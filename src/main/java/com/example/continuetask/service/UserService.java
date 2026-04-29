package com.example.continuetask.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.continuetask.api.user.dto.UserBindRequest;
import com.example.continuetask.api.user.dto.UserProfileResponse;
import com.example.continuetask.common.BizException;
import com.example.continuetask.persistence.entity.UserEntity;
import com.example.continuetask.persistence.mapper.UserMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {
    private final UserMapper userMapper;

    public UserService(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    public UserProfileResponse getProfile(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new BizException(404, "USER_NOT_FOUND");
        }
        return UserProfileResponse.from(user);
    }

    @Transactional
    public Long bind(Long userId, UserBindRequest request) {
        String openid = request.getOpenid();
        boolean hasOpenid = openid != null && !openid.isBlank();
        if (hasOpenid) {
            UserEntity openidOwner = userMapper.selectOne(
                    Wrappers.<UserEntity>lambdaQuery()
                            .eq(UserEntity::getOpenid, openid)
                            .last("limit 1")
            );
            if (openidOwner != null && !openidOwner.getId().equals(userId)) {
                throw new BizException(409, "OPENID_EXISTS");
            }
        }

        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            user = new UserEntity();
            user.setId(userId);
            user.setTotalPoints(0);
            user.setContinuousDays(0);
            user.setMaxContinuousDays(0);
            if (hasOpenid) {
                user.setOpenid(openid);
            }
            user.setXhsAccount(request.getXhsAccount());
            user.setXhsName(request.getXhsName());
            user.setAvatarUrl(request.getAvatarUrl());
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());
            userMapper.insert(user);
        } else {
            if (hasOpenid) {
                user.setOpenid(openid);
            }
            user.setXhsAccount(request.getXhsAccount());
            user.setXhsName(request.getXhsName());
            user.setAvatarUrl(request.getAvatarUrl());
            user.setPhone(request.getPhone());
            user.setAddress(request.getAddress());
            userMapper.updateById(user);
        }
        return userId;
    }
}

