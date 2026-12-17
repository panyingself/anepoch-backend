package com.keeay.anepoch.backend.web.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import javax.annotation.Resource;
import java.util.Map;
import java.util.Set;

/**
 * 启动时接口权限覆盖审计。
 *
 * <p>扫描所有受保护 {@code /api/**} 映射，逐条与接口权限规则匹配；未配置规则的接口会被记录为
 * WARN 日志。配合拦截器“未配置规则默认拒绝”，可以保证新接口不会因为漏配权限而裸奔。</p>
 *
 * @author pany
 */
@Component
@Slf4j
public class ApiPermissionCoverageAuditor implements ApplicationRunner {

    private static final String PROTECTED_PREFIX = "/api/";
    private static final String PUBLIC_AUTH_PREFIX = "/api/auth/";

    @Resource(name = "requestMappingHandlerMapping")
    private RequestMappingHandlerMapping requestMappingHandlerMapping;

    @Resource
    private ApiPermissionRegistry apiPermissionRegistry;

    @Override
    public void run(ApplicationArguments args) {
        int total = 0;
        int missing = 0;
        Map<RequestMappingInfo, HandlerMethod> handlerMethods =
                requestMappingHandlerMapping.getHandlerMethods();
        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMethods.entrySet()) {
            RequestMappingInfo mappingInfo = entry.getKey();
            Set<String> patterns = mappingInfo.getPatternsCondition() == null
                    ? null : mappingInfo.getPatternsCondition().getPatterns();
            if (patterns == null || patterns.isEmpty()) {
                continue;
            }
            Set<RequestMethod> methods = mappingInfo.getMethodsCondition().getMethods();
            for (String pattern : patterns) {
                if (!pattern.startsWith(PROTECTED_PREFIX) || pattern.startsWith(PUBLIC_AUTH_PREFIX)) {
                    continue;
                }
                total++;
                String samplePath = pattern.replaceAll("\\{[^/]+}", "1");
                if (methods.isEmpty()) {
                    // 未限定 HTTP 方法的映射按常见方法逐一核对
                    for (RequestMethod method : RequestMethod.values()) {
                        if (apiPermissionRegistry.match(method.name(), samplePath) == null) {
                            missing++;
                            log.warn("接口未配置权限规则：{} {} -> {}", method.name(), pattern,
                                    entry.getValue().getBeanType().getSimpleName() + "#" + entry.getValue().getMethod().getName());
                        }
                    }
                    continue;
                }
                for (RequestMethod method : methods) {
                    if (apiPermissionRegistry.match(method.name(), samplePath) == null) {
                        missing++;
                        log.warn("接口未配置权限规则：{} {} -> {}", method.name(), pattern,
                                entry.getValue().getBeanType().getSimpleName() + "#" + entry.getValue().getMethod().getName());
                    }
                }
            }
        }
        log.info("接口权限覆盖审计完成：受保护接口 {} 个，未配置规则 {} 个", total, missing);
    }
}
