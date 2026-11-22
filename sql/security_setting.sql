-- ----------------------------
-- 登录安全设置表（单行存储，id 固定为 1）
-- ----------------------------
CREATE TABLE IF NOT EXISTS `security_login_setting` (
    `id` BIGINT NOT NULL COMMENT '主键id，固定为1',
    `sms_login_enabled` TINYINT(1) DEFAULT NULL COMMENT '是否启用短信验证码登录：1是 0否',
    `geetest_enabled` TINYINT(1) DEFAULT NULL COMMENT '是否启用极验行为验证：1是 0否',
    `password_min_length` INT DEFAULT NULL COMMENT '密码最小长度',
    `password_expire_days` INT DEFAULT NULL COMMENT '密码有效期(天)',
    `password_complexity` VARCHAR(64) DEFAULT NULL COMMENT '密码复杂度，逗号分隔：upper,lower,digit,special',
    `password_prohibit_reuse` TINYINT(1) DEFAULT NULL COMMENT '是否禁止重复使用密码：1是 0否',
    `password_reuse_count` INT DEFAULT NULL COMMENT '允许重复使用的历史密码个数',
    `lockout_enabled` TINYINT(1) DEFAULT NULL COMMENT '是否启用登录锁定：1是 0否',
    `lockout_max_fail_count` INT DEFAULT NULL COMMENT '最大登录失败次数',
    `lockout_lock_minutes` INT DEFAULT NULL COMMENT '锁定时长(分钟)',
    `totp_enabled` TINYINT(1) DEFAULT NULL COMMENT '是否启用动态口令：1是 0否',
    `totp_force_bind` TINYINT(1) DEFAULT NULL COMMENT '是否强制绑定动态口令：1是 0否',
    `totp_allow_self_bind` TINYINT(1) DEFAULT NULL COMMENT '是否允许自助绑定：1是 0否',
    `totp_allow_unbind` TINYINT(1) DEFAULT NULL COMMENT '是否允许解绑：1是 0否',
    `session_timeout_minutes` INT DEFAULT NULL COMMENT '会话超时时间(分钟)',
    `session_max_sessions` INT DEFAULT NULL COMMENT '最大会话数',
    `session_single_sign_on` TINYINT(1) DEFAULT NULL COMMENT '是否单点登录：1是 0否',
    `create_user` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_user` VARCHAR(64) DEFAULT NULL COMMENT '修改人',
    `update_time` DATETIME DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '登录安全设置表';

INSERT IGNORE INTO `security_login_setting`
(`id`, `sms_login_enabled`, `geetest_enabled`, `password_min_length`, `password_expire_days`, `password_complexity`, `password_prohibit_reuse`,
 `password_reuse_count`, `lockout_enabled`, `lockout_max_fail_count`, `lockout_lock_minutes`,
 `totp_enabled`, `totp_force_bind`, `totp_allow_self_bind`, `totp_allow_unbind`,
 `session_timeout_minutes`, `session_max_sessions`, `session_single_sign_on`,
 `create_user`, `create_time`, `update_user`, `update_time`)
VALUES
(1, 1, 1, 8, 90, 'upper,lower,digit', 1, 5, 1, 5, 30, 1, 0, 1, 0, 120, 1, 1, 'admin', NOW(), 'admin', NOW());

-- ----------------------------
-- IP 访问规则表
-- ----------------------------
CREATE TABLE IF NOT EXISTS `security_ip_rule` (
    `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键id',
    `ip_value` VARCHAR(128) NOT NULL COMMENT 'IP或CIDR网段',
    `rule_type` VARCHAR(32) NOT NULL COMMENT '规则类型：whitelist 白名单 / blacklist 黑名单',
    `enabled` TINYINT(1) DEFAULT 1 COMMENT '是否启用：1启用 0禁用',
    `remark` VARCHAR(255) DEFAULT NULL COMMENT '备注',
    `create_user` VARCHAR(64) DEFAULT NULL COMMENT '创建人',
    `create_time` DATETIME DEFAULT NULL COMMENT '创建时间',
    `update_user` VARCHAR(64) DEFAULT NULL COMMENT '修改人',
    `update_time` DATETIME DEFAULT NULL COMMENT '修改时间',
    PRIMARY KEY (`id`),
    KEY `idx_rule_type` (`rule_type`)
) ENGINE = InnoDB AUTO_INCREMENT = 1 DEFAULT CHARSET = utf8mb4 COMMENT = 'IP访问规则表';
