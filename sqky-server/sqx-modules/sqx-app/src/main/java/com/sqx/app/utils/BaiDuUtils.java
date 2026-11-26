package com.sqx.app.utils;

import com.alibaba.fastjson2.JSONObject;
import com.sqx.common.redis.utils.ConfigUtil;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 百度云内容审核（文本 / 图片）。
 * 配置项：baiduyun_kaiguan、baiduyun_apikey、baiduyun_secretkey
 */
@Slf4j
@Component
public class BaiDuUtils {

    public static final String CFG_SWITCH = "baiduyun_kaiguan";
    public static final String CFG_API_KEY = "baiduyun_apikey";
    public static final String CFG_SECRET_KEY = "baiduyun_secretkey";

    public enum CensorResult {
        /** 合规 */
        PASS,
        /** 不合规 */
        REJECT,
        /** 接口/配置异常，建议转人工 */
        ERROR
    }

    private static final MediaType FORM = MediaType.parse("application/x-www-form-urlencoded");
    private static final OkHttpClient HTTP = new OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .build();

    /** 是否开启百度云自动审核：1=开，其它=关 */
    public boolean isAutoAuditEnabled() {
        return "1".equals(StringUtils.trimToEmpty(safeConfig(CFG_SWITCH)));
    }

    /** 文本审核；空内容视为通过 */
    public CensorResult censorText(String content) {
        if (StringUtils.isBlank(content)) {
            return CensorResult.PASS;
        }
        try {
            String accessToken = requireAccessToken();
            if (StringUtils.isBlank(accessToken)) {
                return CensorResult.ERROR;
            }
            String body = "text=" + URLEncoder.encode(content.trim(), StandardCharsets.UTF_8.name());
            JSONObject json = postForm(
                    "https://aip.baidubce.com/rest/2.0/solution/v1/text_censor/v2/user_defined?access_token=" + accessToken,
                    body);
            return toResult(json);
        } catch (Exception e) {
            log.error("百度文本审核失败: {}", e.getMessage(), e);
            return CensorResult.ERROR;
        }
    }

    /** 图片审核；全部合规才 PASS，任一无合规 REJECT，接口异常 ERROR */
    public CensorResult censorImages(List<String> imageUrls) {
        List<String> urls = imageUrls == null ? Collections.emptyList() : imageUrls;
        if (urls.isEmpty()) {
            return CensorResult.PASS;
        }
        try {
            String accessToken = requireAccessToken();
            if (StringUtils.isBlank(accessToken)) {
                return CensorResult.ERROR;
            }
            for (String url : urls) {
                if (StringUtils.isBlank(url)) {
                    continue;
                }
                String body = "imgUrl=" + URLEncoder.encode(url.trim(), StandardCharsets.UTF_8.name());
                JSONObject json = postForm(
                        "https://aip.baidubce.com/rest/2.0/solution/v1/img_censor/v2/user_defined?access_token=" + accessToken,
                        body);
                CensorResult one = toResult(json);
                if (one != CensorResult.PASS) {
                    return one;
                }
            }
            return CensorResult.PASS;
        } catch (Exception e) {
            log.error("百度图片审核失败: {}", e.getMessage(), e);
            return CensorResult.ERROR;
        }
    }

    /** @return true 表示审核通过 */
    public boolean passText(String content) {
        return censorText(content) == CensorResult.PASS;
    }

    /** @return true 表示全部图片通过 */
    public boolean passImages(List<String> imageUrls) {
        return censorImages(imageUrls) == CensorResult.PASS;
    }

    /** 兼容旧语义：true=未通过/需拦截 */
    public boolean auditBaiDuText(String content) {
        CensorResult r = censorText(content);
        return r == CensorResult.REJECT;
    }

    /** 兼容旧语义：逗号分隔图片 URL，true=未通过/需拦截 */
    public boolean auditBaiDuImg(String content) {
        if (StringUtils.isBlank(content)) {
            return false;
        }
        List<String> list = new ArrayList<>();
        for (String s : content.split(",")) {
            if (StringUtils.isNotBlank(s)) {
                list.add(s.trim());
            }
        }
        return censorImages(list) == CensorResult.REJECT;
    }

    private String requireAccessToken() {
        String apiKey = StringUtils.trimToEmpty(safeConfig(CFG_API_KEY));
        String secretKey = StringUtils.trimToEmpty(safeConfig(CFG_SECRET_KEY));
        if (StringUtils.isAnyBlank(apiKey, secretKey)) {
            log.warn("百度云 apikey/secretkey 未配置（{} / {}）", CFG_API_KEY, CFG_SECRET_KEY);
            return null;
        }
        return getAccessToken(apiKey, secretKey);
    }

    private String getAccessToken(String apiKey, String secretKey) {
        try {
            String body = "grant_type=client_credentials&client_id=" + URLEncoder.encode(apiKey, StandardCharsets.UTF_8.name())
                    + "&client_secret=" + URLEncoder.encode(secretKey, StandardCharsets.UTF_8.name());
            Request request = new Request.Builder()
                    .url("https://aip.baidubce.com/oauth/2.0/token")
                    .post(RequestBody.create(body, FORM))
                    .addHeader("Content-Type", "application/x-www-form-urlencoded")
                    .build();
            try (Response response = HTTP.newCall(request).execute()) {
                if (response.body() == null) {
                    log.error("获取百度 token 失败：响应体为空");
                    return null;
                }
                String raw = response.body().string();
                JSONObject json = JSONObject.parseObject(raw);
                String token = json == null ? null : json.getString("access_token");
                if (StringUtils.isBlank(token)) {
                    log.error("获取百度 token 失败：{}", raw);
                }
                return token;
            }
        } catch (Exception e) {
            log.error("获取百度 token 失败: {}", e.getMessage(), e);
            return null;
        }
    }

    private JSONObject postForm(String url, String formBody) throws Exception {
        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(formBody, FORM))
                .addHeader("Content-Type", "application/x-www-form-urlencoded")
                .addHeader("Accept", "application/json")
                .build();
        try (Response response = HTTP.newCall(request).execute()) {
            if (response.body() == null) {
                throw new IllegalStateException("百度审核响应体为空");
            }
            String raw = response.body().string();
            JSONObject json = JSONObject.parseObject(raw);
            if (json == null) {
                throw new IllegalStateException("百度审核响应无法解析: " + raw);
            }
            if (json.containsKey("error_code")) {
                log.warn("百度审核接口错误: {}", raw);
                throw new IllegalStateException("百度审核错误: " + json.getString("error_msg"));
            }
            return json;
        }
    }

    private CensorResult toResult(JSONObject json) {
        if (json == null) {
            return CensorResult.ERROR;
        }
        // 1 合规；2 不合规；3 疑似；4 审核失败
        String type = String.valueOf(json.get("conclusionType"));
        if ("1".equals(type)) {
            return CensorResult.PASS;
        }
        if ("2".equals(type) || "3".equals(type)) {
            return CensorResult.REJECT;
        }
        return CensorResult.ERROR;
    }

    private String safeConfig(String key) {
        try {
            return ConfigUtil.getConfigValueOrDefault(key);
        } catch (Exception e) {
            log.warn("读取系统配置 {} 失败: {}", key, e.getMessage());
            return null;
        }
    }
}
