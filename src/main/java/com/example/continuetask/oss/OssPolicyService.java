package com.example.continuetask.oss;

import com.example.continuetask.common.BizException;
import com.example.continuetask.oss.dto.OssPolicyResponse;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
public class OssPolicyService {
    private static final DateTimeFormatter ISO_INSTANT = DateTimeFormatter.ISO_INSTANT.withLocale(Locale.ROOT);

    private final OssProperties ossProperties;

    public OssPolicyService(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
    }

    /**
     * 生成 OSS POST policy 并返回：前端拿到 policy/signature 直接用 wx.uploadFile 直传到 OSS。
     *
     * 注意：
     * 1) 该实现按 Aliyun OSS 的 POST policy 语义生成签名（HMAC-SHA1）。
     * 2) 如果你使用真正 STS，请把临时 accessKeyId/accessKeySecret/securityToken 填到配置中（或后续改为 AssumeRole）。
     */
    public OssPolicyResponse generatePolicy(String fileName, String optionalDirPrefix) {
        String bucket = requireNonBlank(ossProperties.getBucket(), "OSS_BUCKET_MISSING");
        String endpoint = requireNonBlank(ossProperties.getEndpoint(), "OSS_ENDPOINT_MISSING");
        String accessKeyId = requireNonBlank(ossProperties.getAccessKeyId(), "OSS_ACCESS_KEY_ID_MISSING");
        String accessKeySecret = requireNonBlank(ossProperties.getAccessKeySecret(), "OSS_ACCESS_KEY_SECRET_MISSING");

        int expiresInSeconds = 300;
        Instant expiration = Instant.now().plusSeconds(expiresInSeconds);
        String expirationStr = ISO_INSTANT.format(expiration);

        String ext = "";
        if (fileName != null && fileName.contains(".")) {
            ext = fileName.substring(fileName.lastIndexOf('.'));
        }
        String uuid = UUID.randomUUID().toString().replace("-", "");

        String basePrefix = normalizePrefix(ossProperties.getObjectPrefix());
        String dir = optionalDirPrefix == null || optionalDirPrefix.isBlank()
                ? ""
                : normalizePrefix(optionalDirPrefix);

        // key：相对路径（数据库 image_url 也存该相对路径）
        String datePrefix = DateTimeFormatter.ofPattern("yyyy/MM").withZone(ZoneOffset.UTC).format(Instant.now());
        String key = (basePrefix + dir + datePrefix + "/" + uuid + ext).replaceAll("//+", "/");

        String uploadUrl = toOssUploadUrl(endpoint, bucket);

        String securityToken = ossProperties.getSecurityToken();
        boolean hasSecurityToken = securityToken != null && !securityToken.isBlank();

        // 生成 policy JSON
        // conditions 不要太复杂，这里只校验 bucket、key 开头、以及可选的 security token。
        String policyJson = buildPolicyJson(bucket, key, expirationStr, hasSecurityToken, securityToken);
        String policyBase64 = Base64.getEncoder().encodeToString(policyJson.getBytes(StandardCharsets.UTF_8));
        String signature = hmacSha1Base64(policyBase64, accessKeySecret);

        Map<String, String> formData = new HashMap<>();
        formData.put("key", key);
        formData.put("policy", policyBase64);
        formData.put("OSSAccessKeyId", accessKeyId);
        formData.put("signature", signature);
        formData.put("success_action_status", "200");
        if (hasSecurityToken) {
            formData.put("x-oss-security-token", securityToken);
        }

        OssPolicyResponse resp = new OssPolicyResponse();
        resp.setUploadUrl(uploadUrl);
        resp.setKey(key);
        resp.setPolicy(policyBase64);
        resp.setSignature(signature);
        resp.setOssAccessKeyId(accessKeyId);
        resp.setSecurityToken(securityToken);
        resp.setExpiresInSeconds(expiresInSeconds);
        resp.setFormData(formData);
        return resp;
    }

    private String buildPolicyJson(String bucket, String fullKey, String expirationStr, boolean hasSecurityToken, String securityToken) {
        // starts-with 前缀校验：用 key 的“目录部分”即可避免单对象 policy 过窄。
        String keyPrefix = fullKey.substring(0, fullKey.lastIndexOf('/') + 1);
        String escapedKeyPrefix = escapeJson(keyPrefix);
        String escapedKey = escapeJson(fullKey);

        // policy 的条件格式要和 OSS POST policy 要求一致
        StringBuilder sb = new StringBuilder();
        sb.append("{");
        sb.append("\"expiration\":\"").append(expirationStr).append("\",");
        sb.append("\"conditions\":[");
        sb.append("{\"bucket\":\"").append(escapeJson(bucket)).append("\"},");
        sb.append("[\"starts-with\",\"$key\",\"").append(escapedKeyPrefix).append("\"],");
        sb.append("{\"key\":\"").append(escapedKey).append("\"}");
        if (hasSecurityToken) {
            sb.append(",{\"x-oss-security-token\":\"").append(escapeJson(securityToken)).append("\"}");
        }
        sb.append("]");
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String hmacSha1Base64(String dataBase64, String secret) {
        try {
            Mac mac = Mac.getInstance("HmacSHA1");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
            byte[] raw = mac.doFinal(dataBase64.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(raw);
        } catch (Exception e) {
            throw new BizException(500, "OSS_SIGNATURE_GENERATE_FAILED");
        }
    }

    private String toOssUploadUrl(String endpoint, String bucket) {
        String ep = endpoint.trim();
        if (ep.startsWith("http://") || ep.startsWith("https://")) {
            // 兼容：如果 endpoint 已包含协议，这里按 https host 拼 bucket 前缀
            String withoutScheme = ep.replaceFirst("^https?://", "");
            return "https://" + bucket + "." + withoutScheme;
        }
        return "https://" + bucket + "." + ep;
    }

    private String normalizePrefix(String prefix) {
        if (prefix == null) return "";
        String p = prefix.trim();
        if (p.isEmpty()) return "";
        if (!p.endsWith("/")) {
            p = p + "/";
        }
        if (p.startsWith("/")) {
            p = p.substring(1);
        }
        return p;
    }

    private String requireNonBlank(String v, String message) {
        if (v == null || v.isBlank()) {
            throw new BizException(500, message);
        }
        return v.trim();
    }
}

