package com.keeay.anepoch.backend.web.interceptor;

import com.keeay.anepoch.backend.biz.menuinfo.MenuInfoBiz;
import com.keeay.anepoch.backend.biz.userroleinfo.UserRoleInfoBiz;
import com.keeay.anepoch.backend.commons.auth.JwtUtil;
import com.keeay.anepoch.backend.commons.context.LoginUser;
import com.keeay.anepoch.backend.commons.context.UserContext;
import com.keeay.anepoch.backend.web.security.ApiPermissionRegistry;
import io.jsonwebtoken.Claims;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.util.UrlPathHelper;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * 统一接口鉴权拦截器（规则驱动，业务 Controller 零侵入）。
 *
 * <p>处理顺序：</p>
 * <ol>
 *   <li>解析 Authorization Bearer token，非法/过期直接返回 401；</li>
 *   <li>超级管理员（RBAC_ADMIN）直接放行；</li>
 *   <li>按「HTTP 方法 + 请求路径」从 {@link ApiPermissionRegistry} 匹配接口权限规则；</li>
 *   <li>未配置规则的接口默认拒绝（fail-closed），并输出告警日志，避免新接口漏配权限；</li>
 *   <li>校验当前用户角色授权的资源编码，支持 code* 通配；</li>
 *   <li>校验通过后写入 {@link UserContext}，请求结束后清理。</li>
 * </ol>
 *
 * <p>菜单可见性与接口权限解耦：用户即使拥有页面菜单，也必须拥有对应 button/api 资源编码
 * 才能调用写操作接口。</p>
 *
 * @author pany
 */
@Component
@Slf4j
public class PermissionInterceptor implements HandlerInterceptor {

    /** 超级管理员角色编码 */
    private static final String ROLE_SUPER_ADMIN = "RBAC_ADMIN";

    /** 历史超级管理员角色编码，兼容旧数据 */
    private static final String LEGACY_ROLE_SUPER_ADMIN = "1001";

    private static final String BEARER_PREFIX = "Bearer ";

    private static final UrlPathHelper URL_PATH_HELPER = new UrlPathHelper();

    @Resource
    private UserRoleInfoBiz userRoleInfoBiz;

    @Resource
    private MenuInfoBiz menuInfoBiz;

    @Resource
    private ApiPermissionRegistry apiPermissionRegistry;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // CORS 预检请求不做鉴权
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }
        if (!(handler instanceof HandlerMethod)) {
            return true;
        }

        String userCode = resolveUserCode(request);
        if (StringUtils.isBlank(userCode)) {
            log.warn("接口鉴权失败：未携带有效 token，uri={}", request.getRequestURI());
            return reject(response, HttpServletResponse.SC_UNAUTHORIZED, "未登录或登录已过期，请重新登录");
        }

        try {
            List<String> roleCodeList = userRoleInfoBiz.getRoleListByUserCode(userCode);
            if (CollectionUtils.isEmpty(roleCodeList)) {
                log.warn("接口鉴权拒绝：用户无角色，userCode={}, uri={}", userCode, request.getRequestURI());
                return reject(response, HttpServletResponse.SC_FORBIDDEN, "无权限访问该接口");
            }
            if (roleCodeList.contains(ROLE_SUPER_ADMIN) || roleCodeList.contains(LEGACY_ROLE_SUPER_ADMIN)) {
                fillUserContext(request, userCode);
                return true;
            }

            String requestMethod = StringUtils.upperCase(request.getMethod());
            String requestPath = URL_PATH_HELPER.getPathWithinApplication(request);
            ApiPermissionRegistry.ApiPermissionRule rule =
                    apiPermissionRegistry.match(requestMethod, requestPath);
            if (rule == null) {
                // fail-closed：未配置权限规则的接口默认拒绝，避免新接口裸奔
                log.warn("接口未配置权限规则，默认拒绝访问：userCode={}, {} {}", userCode, requestMethod, requestPath);
                return reject(response, HttpServletResponse.SC_FORBIDDEN, "接口未配置访问权限，请联系管理员");
            }

            List<String> grantedCodeList = menuInfoBiz.fetchUserHasMenuCodeList(userCode);
            if (!matchPermission(grantedCodeList, rule.getPermissionCode())) {
                log.warn("接口鉴权拒绝：缺少权限，userCode={}, required={}, {} {}",
                        userCode, rule.getPermissionCode(), requestMethod, requestPath);
                return reject(response, HttpServletResponse.SC_FORBIDDEN, "无权限访问该接口");
            }
        } catch (Exception e) {
            log.warn("接口鉴权异常，按无权限处理，userCode={}, uri={}：{}", userCode, request.getRequestURI(), e.getMessage());
            return reject(response, HttpServletResponse.SC_FORBIDDEN, "无权限访问该接口");
        }

        fillUserContext(request, userCode);
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) {
        UserContext.clear();
    }

    /** 解析 token 中的用户编码，非法或过期返回 null */
    private String resolveUserCode(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (StringUtils.isBlank(authorization) || !StringUtils.startsWith(authorization, BEARER_PREFIX)) {
            return null;
        }
        String token = StringUtils.removeStart(authorization, BEARER_PREFIX).trim();
        if (StringUtils.isBlank(token)) {
            return null;
        }
        try {
            Claims claims = JwtUtil.parse(token);
            Object code = claims.get("user_code");
            return code == null ? null : code.toString();
        } catch (Exception e) {
            log.warn("token 解析失败：{}", e.getMessage());
            return null;
        }
    }

    private void fillUserContext(HttpServletRequest request, String userCode) {
        LoginUser loginUser = new LoginUser();
        loginUser.setUserCode(userCode);
        loginUser.setUserName(resolveUserName(request, userCode));
        UserContext.setUser(loginUser);
    }

    /** 优先使用登录时写入 token 的展示名，兼容旧 token 时回退 userCode */
    private String resolveUserName(HttpServletRequest request, String userCode) {
        String authorization = request.getHeader("Authorization");
        if (StringUtils.isBlank(authorization) || !StringUtils.startsWith(authorization, BEARER_PREFIX)) {
            return userCode;
        }
        try {
            Claims claims = JwtUtil.parse(StringUtils.removeStart(authorization, BEARER_PREFIX).trim());
            Object userName = claims.get("user_name");
            return userName == null || StringUtils.isBlank(userName.toString()) ? userCode : userName.toString();
        } catch (Exception e) {
            return userCode;
        }
    }

    /** 授权编码匹配：精确匹配或以 * 结尾的前缀匹配 */
    private boolean matchPermission(List<String> grantedCodeList, String requiredCode) {
        if (CollectionUtils.isEmpty(grantedCodeList) || StringUtils.isBlank(requiredCode)) {
            return false;
        }
        for (String grantedCode : grantedCodeList) {
            if (StringUtils.isBlank(grantedCode)) {
                continue;
            }
            if (StringUtils.equals(grantedCode, requiredCode)) {
                return true;
            }
            if (StringUtils.endsWith(grantedCode, "*")) {
                String prefix = StringUtils.removeEnd(grantedCode, "*");
                if (StringUtils.startsWith(requiredCode, prefix)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean reject(HttpServletResponse response, int status, String message) throws Exception {
        response.setStatus(status);
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"message\":\"" + message + "\"}");
        return false;
    }
}
