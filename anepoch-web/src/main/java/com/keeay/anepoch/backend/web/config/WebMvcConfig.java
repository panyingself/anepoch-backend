package com.keeay.anepoch.backend.web.config;

import com.keeay.anepoch.backend.web.interceptor.PermissionInterceptor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.annotation.Resource;

/**
 * Web MVC 配置：注册接口级权限拦截器。
 *
 * <p>所有 {@code /api/**} 接口默认要求登录；{@code /api/auth/**} 为登录/验证码/token 解析等公开接口，
 * 不做拦截。接口权限由 ApiPermissionRegistry 中的「HTTP 方法 + 路径」规则统一决定，业务 Controller 无需注解。</p>
 *
 * @author pany
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Resource
    private PermissionInterceptor permissionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(permissionInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/**");
    }
}
