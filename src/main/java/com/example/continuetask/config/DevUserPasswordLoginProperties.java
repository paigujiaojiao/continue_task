package com.example.continuetask.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 仅用于本地/联调：小程序用户账密登录。生产务必保持 {@code enabled=false}。
 */
@ConfigurationProperties(prefix = "app.dev-user-password-login")
public class DevUserPasswordLoginProperties {
    /**
     * 是否开放 {@code POST /api/mp/auth/dev/login}。
     */
    private boolean enabled = false;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
}
