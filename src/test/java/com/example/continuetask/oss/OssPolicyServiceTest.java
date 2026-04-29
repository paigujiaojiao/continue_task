package com.example.continuetask.oss;

import com.example.continuetask.oss.dto.OssPolicyResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 校验 OSS 直传签名与读链 URL 拼接逻辑（不发起真实网络请求）。
 * Bucket/地域与当前 application.yml 示例一致时可确认配置项与代码匹配。
 */
class OssPolicyServiceTest {

    @Test
    void generatePolicy_uploadUrl_matchesBucketAndBeijingEndpoint() {
        OssProperties p = props();
        OssPolicyService svc = new OssPolicyService(p);
        OssPolicyResponse r = svc.generatePolicy("photo.jpg", null);
        assertEquals("https://red-book-xiaochengxu.oss-cn-beijing.aliyuncs.com", r.getUploadUrl());
        assertNotNull(r.getKey());
        assertTrue(r.getKey().startsWith("uploads/"));
        assertNotNull(r.getPolicy());
        assertNotNull(r.getSignature());
        assertFalse(r.getFormData().isEmpty());
    }

    @Test
    void ossUrlService_toCdnUrl() {
        OssUrlService urls = new OssUrlService(props());
        assertEquals(
                "https://red-book-xiaochengxu.oss-cn-beijing.aliyuncs.com/uploads/2026/01/a.png",
                urls.toCdnUrl("uploads/2026/01/a.png")
        );
    }

    private static OssProperties props() {
        OssProperties p = new OssProperties();
        p.setEndpoint("oss-cn-beijing.aliyuncs.com");
        p.setBucket("red-book-xiaochengxu");
        p.setCdnDomain("https://red-book-xiaochengxu.oss-cn-beijing.aliyuncs.com");
        p.setAccessKeyId("dummyAccessKeyIdForUnitTest");
        p.setAccessKeySecret("dummyAccessKeySecretForUnitTest");
        p.setObjectPrefix("uploads/");
        p.setThumbnailWidth(200);
        return p;
    }
}
