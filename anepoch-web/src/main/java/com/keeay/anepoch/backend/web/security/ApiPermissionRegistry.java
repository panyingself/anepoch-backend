package com.keeay.anepoch.backend.web.security;

import com.keeay.anepoch.backend.commons.model.MenuInfo;
import com.keeay.anepoch.backend.service.service.menuinfo.MenuInfoService;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 接口权限规则注册表（生产实践：规则集中配置、内存缓存、按需刷新）。
 *
 * <p>规则来源：资源管理中 type=button/api 且配置了 path + http_method 的资源节点。
 * 请求进入时按「HTTP 方法 + 最匹配路径」定位权限编码，业务 Controller 无需任何注解。</p>
 *
 * <p>规则默认每 30 秒自动刷新；资源新增/编辑/删除后由 ResourceAdminController 主动调用
 * {@link #refresh()} 立即生效。</p>
 *
 * @author pany
 */
@Component
@Slf4j
public class ApiPermissionRegistry {

    /** 规则自动刷新间隔 */
    private static final long REFRESH_INTERVAL_MS = 30_000L;

    /** 允许参与接口鉴权的资源类型：2 按钮、3 接口 */
    private static final int TYPE_BUTTON = 2;
    private static final int TYPE_API = 3;

    @Resource
    private MenuInfoService menuInfoService;

    private final AntPathMatcher pathMatcher = new AntPathMatcher();

    private volatile List<ApiPermissionRule> rules = Collections.emptyList();

    private volatile long lastLoadTime = 0L;

    /**
     * 匹配请求对应的权限规则；未配置时返回 null（调用方默认拒绝）。
     */
    public ApiPermissionRule match(String httpMethod, String requestPath) {
        ensureFresh();
        if (StringUtils.isAnyBlank(httpMethod, requestPath)) {
            return null;
        }
        List<ApiPermissionRule> matched = new ArrayList<>();
        for (ApiPermissionRule rule : rules) {
            if (!StringUtils.equalsIgnoreCase(rule.getHttpMethod(), httpMethod)) {
                continue;
            }
            if (StringUtils.equals(rule.getPathPattern(), requestPath)
                    || pathMatcher.match(rule.getPathPattern(), requestPath)) {
                matched.add(rule);
            }
        }
        if (matched.isEmpty()) {
            return null;
        }
        // 精确路径优先于通配路径（AntPathMatcher 自带最具体匹配排序）
        java.util.Comparator<String> patternComparator = pathMatcher.getPatternComparator(requestPath);
        matched.sort((left, right) ->
                patternComparator.compare(left.getPathPattern(), right.getPathPattern()));
        return matched.get(0);
    }

    /** 资源变更后立即刷新规则 */
    public void refresh() {
        reload();
    }

    public List<ApiPermissionRule> getRules() {
        ensureFresh();
        return Collections.unmodifiableList(rules);
    }

    private synchronized void ensureFresh() {
        if (System.currentTimeMillis() - lastLoadTime > REFRESH_INTERVAL_MS) {
            reload();
        }
    }

    private synchronized void reload() {
        long start = System.currentTimeMillis();
        List<ApiPermissionRule> loaded = new ArrayList<>();
        try {
            List<MenuInfo> menuList = menuInfoService.list(new MenuInfo());
            if (CollectionUtils.isNotEmpty(menuList)) {
                for (MenuInfo menu : menuList) {
                    if (menu.getType() == null
                            || (menu.getType() != TYPE_BUTTON && menu.getType() != TYPE_API)) {
                        continue;
                    }
                    if (StringUtils.isAnyBlank(menu.getPath(), menu.getHttpMethod(), menu.getMenuCode())) {
                        continue;
                    }
                    loaded.add(new ApiPermissionRule(
                            StringUtils.upperCase(StringUtils.trim(menu.getHttpMethod())),
                            StringUtils.trim(menu.getPath()),
                            StringUtils.trim(menu.getMenuCode())));
                }
            }
            rules = Collections.unmodifiableList(loaded);
            lastLoadTime = System.currentTimeMillis();
            log.info("接口权限规则已加载：{} 条，耗时 {}ms", loaded.size(), System.currentTimeMillis() - start);
        } catch (Exception e) {
            // 加载失败时保留上一版规则，避免全站接口因数据库抖动不可用
            lastLoadTime = System.currentTimeMillis();
            log.error("接口权限规则加载失败，沿用上一版规则（{} 条）", rules.size(), e);
        }
    }

    /**
     * 单条接口权限规则。
     */
    @Getter
    public static class ApiPermissionRule {

        /** HTTP 方法：GET/POST/PUT/DELETE */
        private final String httpMethod;

        /** 请求路径，支持 Ant 通配，如 /api/admin/roles/*\/resources */
        private final String pathPattern;

        /** 需要的权限编码 */
        private final String permissionCode;

        public ApiPermissionRule(String httpMethod, String pathPattern, String permissionCode) {
            this.httpMethod = httpMethod;
            this.pathPattern = pathPattern;
            this.permissionCode = permissionCode;
        }
    }
}
