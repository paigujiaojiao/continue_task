package com.example.continuetask.api.auth.dto;

import com.example.continuetask.persistence.entity.AdminUserEntity;

import java.time.LocalDateTime;

public record AdminProfileResponse(
        Long id,
        String username,
        Integer enabled,
        LocalDateTime createTime
) {
    public static AdminProfileResponse from(AdminUserEntity e) {
        return new AdminProfileResponse(e.getId(), e.getUsername(), e.getEnabled(), e.getCreateTime());
    }
}
