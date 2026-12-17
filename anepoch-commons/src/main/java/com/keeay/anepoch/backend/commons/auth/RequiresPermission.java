package com.keeay.anepoch.backend.commons.auth;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 接口级权限校验注解。
 *
 * <p>标注在 Controller 方法（或类）上，由 {@code PermissionInterceptor} 在请求进入时校验当前登录用户
 * 是否拥有对应资源编码。权限编码即资源管理中维护的 button/api 节点 code，例如
 * {@code admin:system:users:add}。</p>
 *
 * <p>未标注该注解的接口只要求登录，不要求具体资源权限；因此所有需要控制的操作接口都应显式标注。</p>
 *
 * @author pany
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequiresPermission {

    /**
     * 所需权限编码。默认满足任意一个即可。
     */
    String[] value();

    /**
     * 是否要求同时满足 value 中的全部编码，默认 false（满足任意一个即可）。
     */
    boolean requireAll() default false;
}
