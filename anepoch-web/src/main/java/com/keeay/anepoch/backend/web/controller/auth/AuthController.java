package com.keeay.anepoch.backend.web.controller.auth;

import com.keeay.anepoch.backend.biz.auth.AuthBiz;
import com.keeay.anepoch.backend.biz.auth.AuthBizImpl;
import com.keeay.anepoch.backend.biz.menuinfo.MenuInfoBiz;
import com.keeay.anepoch.backend.biz.menuinfo.bo.MenuInfoBo;
import com.keeay.anepoch.backend.biz.securityloginsetting.SecurityLoginSettingBiz;
import com.keeay.anepoch.backend.biz.securityloginsetting.bo.SecurityLoginSettingBo;
import com.keeay.anepoch.backend.web.controller.admin.common.WebDateUtils;
import com.keeay.anepoch.backend.web.controller.admin.resource.response.ResourceNodeResponse;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import java.util.*;

/**
 * 统一认证接口。
 *
 * <p>所有路径：{@code /api/auth/*}，context-path = /keeay-user。
 * 前端请求完整路径 = {@code /keeay-user/api/auth/*}。</p>
 *
 * <h3>接口清单</h3>
 * <ul>
 *   <li>POST /login       —— 账密登录（可选带极验三参前置校验）</li>
 *   <li>POST /sms/send    —— 发送短信验证码</li>
 *   <li>POST /sms/login   —— 短信验证码登录</li>
 *   <li>POST /totp/setup  —— 生成 TOTP 绑定信息</li>
 *   <li>POST /totp/enable —— 启用 TOTP</li>
 *   <li>POST /totp/login  —— 账密 + TOTP 二次验证登录</li>
 *   <li>POST /geetest/verify —— 极验独立校验</li>
 *   <li>GET  /captcha     —— 极验 register（开发环境 mock fallback）</li>
 *   <li>GET  /me          —— 解析 token 返回当前 userCode</li>
 *   <li>GET  /menus       —— 解析 token 返回当前用户有权限的菜单树（核心权限接口）</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private static final String ROOT_PARENT_CODE = "-1";

    private static final Map<Integer, String> TYPE_NAME_MAP = new HashMap<Integer, String>() {{
        put(0, "catalog");
        put(1, "menu");
        put(2, "button");
        put(3, "api");
    }};

    @Resource
    private AuthBiz authBiz;
    @Resource
    private AuthBizImpl authBizImpl;
    @Resource
    private MenuInfoBiz menuInfoBiz;
    @Resource
    private SecurityLoginSettingBiz securityLoginSettingBiz;

    // ============================ 登录方式配置 ============================

    /**
     * 登录页获取登录方式配置（公开接口，无需登录）。
     *
     * <p>数据来源：用户中台「安全管理-登录安全」单行配置；无记录时由 Biz 自动写入默认值。
     * 前端据此决定是否展示极验行为验证、短信登录入口，以及账密通过后是否需要 OTP 二次验证。</p>
     */
    @GetMapping("/login-options")
    public Map<String, Object> loginOptions() {
        SecurityLoginSettingBo setting = securityLoginSettingBiz.fetchSetting();
        boolean geetestEnabled = Boolean.TRUE.equals(setting.getGeetestEnabled());
        boolean smsEnabled = Boolean.TRUE.equals(setting.getSmsLoginEnabled());
        boolean totpEnabled = Boolean.TRUE.equals(setting.getTotpEnabled());
        log.info("登录页读取登录方式配置：geetestEnabled={}, smsEnabled={}, totpEnabled={}",
                geetestEnabled, smsEnabled, totpEnabled);
        Map<String, Object> m = new HashMap<>();
        m.put("geetestEnabled", geetestEnabled);
        m.put("smsEnabled", smsEnabled);
        m.put("totpEnabled", totpEnabled);
        return ok(m);
    }

    // ============================ 账密登录 ============================

    @Data
    public static class PasswordLoginReq {
        private String username;
        private String password;
        /** 极验 v3 前端回调三参（中台启用极验时必填） */
        private String geetestChallenge;
        private String geetestValidate;
        private String geetestSeccode;
        /** 中台启用短信登录时必填：账号绑定手机号收到的短信验证码（手机号由后端按用户名查询） */
        private String smsCode;
    }

    /** 账密登录：极验、短信验证码是否必填由中台登录安全配置决定。 */
    @PostMapping("/login")
    public Map<String, Object> loginByPassword(@RequestBody PasswordLoginReq req) {
        return ok(authBizImpl.loginByPassword(req.getUsername(), req.getPassword(),
                req.getGeetestChallenge(), req.getGeetestValidate(), req.getGeetestSeccode(),
                req.getSmsCode()));
    }

    // ============================ 短信登录 ============================

    @Data
    public static class SmsSendReq {
        /** 登录页按用户名向账号绑定手机号发码 */
        private String username;
        /** 兼容按手机号发码 */
        private String phone;
    }
    @Data
    public static class SmsLoginReq { private String phone; private String smsCode; }

    @PostMapping("/sms/send")
    public Map<String, Object> sendSms(@RequestBody SmsSendReq req) {
        // 优先按用户名向账号绑定手机号发送，避免登录页要求用户手动输入手机号
        if (StringUtils.isNotBlank(req.getUsername())) {
            return ok(authBizImpl.sendSmsCodeByUsername(req.getUsername()));
        }
        return ok(authBiz.sendSmsCode(req.getPhone()));
    }

    @PostMapping("/sms/login")
    public Map<String, Object> loginBySms(@RequestBody SmsLoginReq req) {
        return ok(authBiz.loginBySms(req.getPhone(), req.getSmsCode()));
    }

    // ============================ TOTP / FreeOTP ============================

    @Data
    public static class TotpSetupReq { private String username; }
    @Data
    public static class TotpEnableReq {
        private String username;
        private Integer totpCode;
    }
    @Data
    public static class TotpLoginReq {
        private String username;
        private String password;
        private Integer totpCode;
    }

    @PostMapping("/totp/setup")
    public Map<String, Object> setupTotp(@RequestBody TotpSetupReq req) {
        return ok(authBiz.setupTotp(req.getUsername()));
    }

    @PostMapping("/totp/enable")
    public Map<String, Object> enableTotp(@RequestBody TotpEnableReq req) {
        return ok(authBiz.enableTotp(req.getUsername(),
                req.getTotpCode() == null ? 0 : req.getTotpCode()));
    }

    @PostMapping("/totp/login")
    public Map<String, Object> loginWithTotp(@RequestBody TotpLoginReq req) {
        return ok(authBiz.loginWithTotp(req.getUsername(), req.getPassword(),
                req.getTotpCode() == null ? 0 : req.getTotpCode()));
    }

    // ============================ 极验行为验证 v3 ============================

    @Data
    public static class GeetestVerifyReq {
        private String challenge;
        private String validate;
        private String seccode;
    }

    /** 极验 register（开发环境 mock fallback） */
    @GetMapping("/captcha")
    public Map<String, Object> getCaptcha() {
        return ok(authBiz.getCaptcha());
    }

    /** 极验独立校验 */
    @PostMapping("/geetest/verify")
    public Map<String, Object> geetestVerify(@RequestBody GeetestVerifyReq req) {
        boolean ok = authBizImpl.geetestValidate(req.getChallenge(), req.getValidate(), req.getSeccode());
        Map<String, Object> m = new HashMap<>();
        m.put("ok", ok);
        return ok(m);
    }

    // ============================ Token 解析 ============================

    /** 解析 header 中的 token，返回当前 userCode。 */
    @GetMapping("/me")
    public Map<String, Object> me(@RequestHeader(value = "Authorization", required = false) String auth) {
        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) token = auth.substring(7);
        String code = token == null ? null : authBiz.resolveToken(token);
        Map<String, Object> m = new HashMap<>();
        m.put("userCode", code);
        m.put("authenticated", code != null);
        return ok(m);
    }

    // ============================ 核心：按用户权限返回菜单树 ============================

    /**
     * 解析 token，返回当前登录用户有权限的菜单树。
     * 路由到中台后侧边栏和 Portal 卡片均从此树渲染。
     *
     * <p>RBAC 链路：user → user_role_info.role_code_list 拆角色 →
     * role_menu_info.menu_codes 拆菜单编码 → menu_info 补祖先节点 → 树化返回</p>
     */
    @GetMapping("/menus")
    public Map<String, Object> menus(@RequestHeader(value = "Authorization", required = false) String auth) {
        String token = null;
        if (auth != null && auth.startsWith("Bearer ")) token = auth.substring(7);
        String userCode = token == null ? null : authBiz.resolveToken(token);
        if (userCode == null) {
            return ok(Collections.emptyList());
        }
        try {
            List<MenuInfoBo> userTree = menuInfoBiz.fetchUserTreeList(userCode);
            if (CollectionUtils.isEmpty(userTree)) {
                return ok(Collections.emptyList());
            }
            // 构建 code → id 映射（用于设置 parentId）
            List<MenuInfoBo> flat = flatten(userTree);
            Map<String, Long> codeIdMap = new HashMap<>();
            for (MenuInfoBo b : flat) codeIdMap.put(b.getMenuCode(), b.getId());
            List<ResourceNodeResponse> result = new ArrayList<>();
            for (MenuInfoBo bo : userTree) result.add(toNodeResponse(bo, codeIdMap));
            return ok(result);
        } catch (Exception e) {
            log.warn("查询用户菜单失败 userCode={}：{}，返回空列表", userCode, e.getMessage());
            return ok(Collections.emptyList());
        }
    }

    // ============================ 工具方法 ============================

    private List<MenuInfoBo> flatten(List<MenuInfoBo> tree) {
        List<MenuInfoBo> out = new ArrayList<>();
        flatten(tree, out);
        return out;
    }

    private void flatten(List<MenuInfoBo> tree, List<MenuInfoBo> out) {
        if (CollectionUtils.isEmpty(tree)) return;
        for (MenuInfoBo node : tree) {
            out.add(node);
            flatten(node.getChildren(), out);
        }
    }

    private ResourceNodeResponse toNodeResponse(MenuInfoBo bo, Map<String, Long> codeIdMap) {
        ResourceNodeResponse r = new ResourceNodeResponse();
        r.setId(bo.getId());
        if (!StringUtils.equals(bo.getParentMenuCode(), ROOT_PARENT_CODE)) {
            r.setParentId(codeIdMap.get(bo.getParentMenuCode()));
        }
        r.setType(TYPE_NAME_MAP.getOrDefault(bo.getType(), "menu"));
        r.setName(bo.getMenuName());
        r.setCode(bo.getMenuCode());
        r.setPath(bo.getPath());
        r.setHttpMethod(bo.getHttpMethod());
        r.setSort(bo.getSort() == null ? 0 : bo.getSort());
        r.setStatus(1);
        r.setCreatedAt(WebDateUtils.format(bo.getCreateTime()));
        if (CollectionUtils.isNotEmpty(bo.getChildren())) {
            List<ResourceNodeResponse> children = new ArrayList<>();
            for (MenuInfoBo child : bo.getChildren()) children.add(toNodeResponse(child, codeIdMap));
            r.setChildren(children);
        }
        return r;
    }

    /** 统一响应包装 */
    private Map<String, Object> ok(Object data) {
        Map<String, Object> r = new HashMap<>();
        r.put("code", 0);
        r.put("message", "success");
        r.put("data", data);
        return r;
    }
}
