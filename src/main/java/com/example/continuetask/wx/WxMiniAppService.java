package com.example.continuetask.wx;

import com.example.continuetask.common.BizException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

@Service
public class WxMiniAppService {
    private static final String CODE2SESSION = "https://api.weixin.qq.com/sns/jscode2session";

    private final WxMiniAppProperties properties;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .build();

    public WxMiniAppService(WxMiniAppProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    /**
     * 使用 wx.login 返回的 code 换取 openid。
     */
    public String codeToOpenid(String jsCode) {
        if (properties.getAppId() == null || properties.getAppId().isBlank()
                || properties.getAppSecret() == null || properties.getAppSecret().isBlank()) {
            throw new BizException(503, "WECHAT_NOT_CONFIGURED");
        }
        String url = CODE2SESSION
                + "?appid=" + urlEncode(properties.getAppId())
                + "&secret=" + urlEncode(properties.getAppSecret())
                + "&js_code=" + urlEncode(jsCode)
                + "&grant_type=authorization_code";
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .timeout(Duration.ofSeconds(15))
                    .build();
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            JsonNode root = objectMapper.readTree(response.body());
            if (root.hasNonNull("errcode") && root.get("errcode").asInt() != 0) {
                String msg = root.has("errmsg") ? root.get("errmsg").asText() : "wechat error";
                throw new BizException(400, "WECHAT_CODE_INVALID: " + msg);
            }
            if (!root.hasNonNull("openid")) {
                throw new BizException(502, "WECHAT_RESPONSE_INVALID");
            }
            return root.get("openid").asText();
        } catch (BizException e) {
            throw e;
        } catch (Exception e) {
            throw new BizException(502, "WECHAT_REQUEST_FAILED");
        }
    }

    private static String urlEncode(String s) {
        return URLEncoder.encode(s, StandardCharsets.UTF_8);
    }
}
