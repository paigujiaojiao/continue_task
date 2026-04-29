package com.example.continuetask.api.user.dto;

import com.example.continuetask.persistence.entity.UserEntity;

public record UserProfileResponse(
        Long id,
        String openid,
        String username,
        String xhsAccount,
        String xhsName,
        String avatarUrl,
        String phone,
        String address,
        Integer totalPoints,
        Integer continuousDays,
        Integer maxContinuousDays
) {
    public static UserProfileResponse from(UserEntity u) {
        return new UserProfileResponse(
                u.getId(),
                u.getOpenid(),
                u.getUsername(),
                u.getXhsAccount(),
                u.getXhsName(),
                u.getAvatarUrl(),
                u.getPhone(),
                u.getAddress(),
                u.getTotalPoints(),
                u.getContinuousDays(),
                u.getMaxContinuousDays()
        );
    }
}
