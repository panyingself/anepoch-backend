package com.keeay.anepoch.backend.biz.auth;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.codec.digest.DigestUtils;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 极验行为验证 v3 接入（精简版）。
 *
 * <p>协议参考：https://docs.geetest.com/captcha/apirefer/api/server/
 * 仅实现两个核心动作：register（初始化获取 challenge）和 validate（服务端二次校验）。</p>
 *
 * <p>开发环境使用极验官方 demo 凭证。生产环境从 GeeTest Dashboard 替换 captchaId/captchaKey。
 * 若极验服务不可用（网络 / 凭证过期），自动降级为本地 mock 模式——前端会感知到 fallback=true，
 * 可选择跳过极验 widget 直接提交，保证本地开发流程不断。</p>
 */
@Component
@Slf4j
public class GeeTestService {

    /** 极验官方 v3 demo 凭证（可用于本地开发联调） */
    static final String DEMO_CAPTCHA_ID = "32844476f2f8e840963a81b45c02a041";
    static final String DEMO_CAPTCHA_KEY = "e4162854a1e5cf9d5fee2e767b2f4f08";

    /** 替换成你们实际配置即可（抽 yaml 更规范，这里先硬编码） */
    private final String captchaId = DEMO_CAPTCHA_ID;
    private final String captchaKey = DEMO_CAPTCHA_KEY;

    /** 极验 v3 服务端注册接口 */
    private static final String REGISTER_URL =
            "https://api.geetest.com/register?gt=%s&digestmod=md5&protocol=https";

    /** 极验 v3 服务端校验接口 */
    private static final String VALIDATE_URL =
            "https://api.geetest.com/validate?gt=%s&challenge=%s&validate=%s&seccode=%s";

    /** 极验 v3 服务端校验接口 */
    private static final String GEETEST_PUBLIC_KEY = "极验行为验证";

    /** mock challenge 前缀——validate 遇到它直接放行 */
    private static final String MOCK_PREFIX = "mock-";

    /**
     * 调用极验 register 接口，获取 challenge 并生成 sign。
     * 极验服务不可用时返回本地 mock 数据。
     */
    public Map<String, Object> register() {
        Map<String, Object> result = new HashMap<>();
        result.put("captchaId", captchaId);
        result.put("captchaKey", captchaKey);
        result.put("gt", captchaId);

        HttpURLConnection conn = null;
        try {
            URL url = new URL(String.format(REGISTER_URL, captchaId));
            conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            conn.setRequestMethod("GET");

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }

            String body = sb.toString();
            if (body.contains("\"success\":1")) {
                String challenge = extract(body, "challenge");
                String sign = DigestUtils.md5Hex(challenge + GEETEST_PUBLIC_KEY + captchaKey);
                result.put("challenge", challenge);
                result.put("sign", sign);
                result.put("fallback", false);
                log.info("极验 register 成功 challenge={}", challenge);
                return result;
            } else {
                log.warn("极验 register 返回 success!=1，降级 mock mode");
            }
        } catch (Exception e) {
            log.warn("极验 register 调用失败：{}，降级 mock mode", e.getMessage());
        } finally {
            if (conn != null) conn.disconnect();
        }

        // —— 降级：本地 mock ——
        String mockChallenge = MOCK_PREFIX + UUID.randomUUID().toString().replace("-", "").substring(0, 16);
        String mockSign = DigestUtils.md5Hex(mockChallenge + GEETEST_PUBLIC_KEY + captchaKey);
        result.put("challenge", mockChallenge);
        result.put("sign", mockSign);
        result.put("fallback", true);
        log.info("极验 mock register 返回 challenge={}", mockChallenge);
        return result;
    }

    /**
     * 极验服务端二次校验。mock challenge 直接放行。
     */
    public boolean validate(String challenge, String validate, String seccode) {
        if (challenge == null || validate == null || seccode == null) {
            log.warn("极验 validate 参数不全 challenge={}", challenge);
            return false;
        }

        // mock 模式：challenge 以 "mock-" 开头，直接放行（前端极验 widget 没起来时的兜底）
        if (challenge.startsWith(MOCK_PREFIX)) {
            log.info("极验 mock validate 放行 challenge={}", challenge);
            return true;
        }

        HttpURLConnection conn = null;
        try {
            String url = String.format(VALIDATE_URL,
                    captchaId,
                    URLEncoder.encode(challenge, "UTF-8"),
                    URLEncoder.encode(validate, "UTF-8"),
                    URLEncoder.encode(seccode, "UTF-8"));
            conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            conn.setRequestMethod("GET");

            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while ((line = br.readLine()) != null) sb.append(line);
            }
            String body = sb.toString();
            boolean ok = body.contains("\"result\":\"success\"");
            log.info("极验 validate challenge={} result={}", challenge, ok ? "SUCCESS" : ("FAIL " + body));
            return ok;
        } catch (Exception e) {
            log.warn("极验 validate 调用失败：{}", e.getMessage());
            return false;
        } finally {
            if (conn != null) conn.disconnect();
        }
    }

    /** 从 JSON 字符串里简单提取字段值（避免加 fastjson/gson 依赖） */
    private static String extract(String json, String key) {
        String pat = "\"" + key + "\"";
        int s = json.indexOf(pat);
        if (s < 0) return null;
        s = json.indexOf(':', s + pat.length()) + 1;
        while (s < json.length() && Character.isWhitespace(json.charAt(s))) s++;
        if (s >= json.length() || json.charAt(s) != '"') return null;
        int e = json.indexOf('"', s + 1);
        return e < 0 ? null : json.substring(s + 1, e);
    }
}
