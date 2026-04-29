package com.example.continuetask.oss;

import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class OssUrlService {
    private final OssProperties ossProperties;

    public OssUrlService(OssProperties ossProperties) {
        this.ossProperties = ossProperties;
    }

    /**
     * 数据库存储的是相对路径，例如 `uploads/2023/xx.jpg`
     * 返回时统一拼 CDN 域名前缀。
     */
    public String toCdnUrl(String relativePath) {
        if (!StringUtils.hasText(relativePath)) {
            return null;
        }
        String cdn = trimTrailingSlash(ossProperties.getCdnDomain());
        String rel = trimLeadingSlash(relativePath);
        return cdn + "/" + rel;
    }

    /**
     * 列表预览：在 URL 后拼接缩略图参数，极低流量极速预览。
     * 例如：`.../uploads/2023/xx.jpg?x-oss-process=image/resize,w_200`
     */
    public String toThumbnailUrl(String relativePath) {
        String baseUrl = toCdnUrl(relativePath);
        if (baseUrl == null) {
            return null;
        }
        int width = ossProperties.getThumbnailWidth() == null ? 200 : ossProperties.getThumbnailWidth();
        return appendOssProcessParam(baseUrl, "image/resize,w_" + width);
    }

    private String appendOssProcessParam(String url, String ossProcessValue) {
        // 若已经有 query，追加 &，否则追加 ?
        String sep = url.contains("?") ? "&" : "?";
        String param = "x-oss-process=" + ossProcessValue;
        return url + sep + param;
    }

    private String trimTrailingSlash(String s) {
        if (s == null) return "";
        return s.replaceAll("/$", "");
    }

    private String trimLeadingSlash(String s) {
        if (s == null) return "";
        return s.replaceAll("^/+", "");
    }
}

