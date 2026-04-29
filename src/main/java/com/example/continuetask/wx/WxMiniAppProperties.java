package com.example.continuetask.wx;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "wx.miniapp")
public class WxMiniAppProperties {
    /**
     * 微信小程序 AppID（微信公众平台获取）
     */
    private String appId = "";
    /**
     * 微信小程序 AppSecret
     */
    private String appSecret = "";

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getAppSecret() {
        return appSecret;
    }

    public void setAppSecret(String appSecret) {
        this.appSecret = appSecret;
    }
}
