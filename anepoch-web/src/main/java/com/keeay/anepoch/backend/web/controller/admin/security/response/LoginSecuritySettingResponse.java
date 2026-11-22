package com.keeay.anepoch.backend.web.controller.admin.security.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 登录安全设置响应，字段对齐前端 LoginSecuritySetting
 *
 * @author pany
 */
@Data
public class LoginSecuritySettingResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 密码策略
     */
    private Password password;

    /**
     * 登录锁定策略
     */
    private Lockout lockout;

    /**
     * 动态口令策略
     */
    private Totp totp;

    /**
     * 会话策略
     */
    private Session session;

    /**
     * 登录方式
     */
    private Login login;

    /**
     * 登录方式
     */
    @Data
    public static class Login implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 是否启用短信验证码登录
         */
        private Boolean smsEnabled;

        /**
         * 是否启用极验行为验证
         */
        private Boolean geetestEnabled;
    }

    /**
     * 密码策略
     */
    @Data
    public static class Password implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 密码最小长度
         */
        private Integer minLength;

        /**
         * 密码有效期(天)
         */
        private Integer expireDays;

        /**
         * 密码复杂度：upper/lower/digit/special
         */
        private List<String> complexity;

        /**
         * 是否禁止重复使用密码
         */
        private Boolean prohibitReuse;

        /**
         * 允许重复使用的历史密码个数
         */
        private Integer reuseCount;
    }

    /**
     * 登录锁定策略
     */
    @Data
    public static class Lockout implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 是否启用登录锁定
         */
        private Boolean enabled;

        /**
         * 最大登录失败次数
         */
        private Integer maxFailCount;

        /**
         * 锁定时长(分钟)
         */
        private Integer lockMinutes;
    }

    /**
     * 动态口令策略
     */
    @Data
    public static class Totp implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 是否启用动态口令
         */
        private Boolean enabled;

        /**
         * 是否强制绑定
         */
        private Boolean forceBind;

        /**
         * 是否允许自助绑定
         */
        private Boolean allowSelfBind;

        /**
         * 是否允许解绑
         */
        private Boolean allowUnbind;
    }

    /**
     * 会话策略
     */
    @Data
    public static class Session implements Serializable {

        private static final long serialVersionUID = 1L;

        /**
         * 会话超时时间(分钟)
         */
        private Integer timeoutMinutes;

        /**
         * 最大会话数
         */
        private Integer maxSessions;

        /**
         * 是否单点登录
         */
        private Boolean singleSignOn;
    }
}
