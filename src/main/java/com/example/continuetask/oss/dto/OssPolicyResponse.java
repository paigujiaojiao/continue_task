package com.example.continuetask.oss.dto;

import java.util.Map;

public class OssPolicyResponse {
    private String uploadUrl; // 直传上传地址（OSS bucket 域名）
    private String key;        // 对象相对路径：例如 uploads/2026/04/xx.jpg

    // POST policy fields
    private String policy;
    private String signature;
    private String ossAccessKeyId;
    private String securityToken; // 若未配置/不使用 STS，可为空

    private Integer expiresInSeconds;

    // 小程序上传用：直接把该 Map 作为 formData
    private Map<String, String> formData;

    public String getUploadUrl() {
        return uploadUrl;
    }

    public void setUploadUrl(String uploadUrl) {
        this.uploadUrl = uploadUrl;
    }

    public String getKey() {
        return key;
    }

    public void setKey(String key) {
        this.key = key;
    }

    public String getPolicy() {
        return policy;
    }

    public void setPolicy(String policy) {
        this.policy = policy;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getOssAccessKeyId() {
        return ossAccessKeyId;
    }

    public void setOssAccessKeyId(String ossAccessKeyId) {
        this.ossAccessKeyId = ossAccessKeyId;
    }

    public String getSecurityToken() {
        return securityToken;
    }

    public void setSecurityToken(String securityToken) {
        this.securityToken = securityToken;
    }

    public Integer getExpiresInSeconds() {
        return expiresInSeconds;
    }

    public void setExpiresInSeconds(Integer expiresInSeconds) {
        this.expiresInSeconds = expiresInSeconds;
    }

    public Map<String, String> getFormData() {
        return formData;
    }

    public void setFormData(Map<String, String> formData) {
        this.formData = formData;
    }
}

