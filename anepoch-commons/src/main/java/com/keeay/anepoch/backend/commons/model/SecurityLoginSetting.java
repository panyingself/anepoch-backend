package com.keeay.anepoch.backend.commons.model;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

/**
 * 登录安全设置（单行存储，id 固定为 1）
 *
 * @author pany
 */
@Data
public class SecurityLoginSetting implements Serializable {
	/** 主键id */
	private Long id;
	/** 是否启用短信验证码登录 */
	private Boolean smsLoginEnabled;
	/** 是否启用极验行为验证 */
	private Boolean geetestEnabled;
	/** 密码最小长度 */
	private Integer passwordMinLength;
	/** 密码有效期(天) */
	private Integer passwordExpireDays;
	/** 密码复杂度，逗号分隔：upper,lower,digit,special */
	private String passwordComplexity;
	/** 是否禁止重复使用密码 */
	private Boolean passwordProhibitReuse;
	/** 允许重复使用的历史密码个数 */
	private Integer passwordReuseCount;
	/** 是否启用登录锁定 */
	private Boolean lockoutEnabled;
	/** 最大登录失败次数 */
	private Integer lockoutMaxFailCount;
	/** 锁定时长(分钟) */
	private Integer lockoutLockMinutes;
	/** 是否启用动态口令 */
	private Boolean totpEnabled;
	/** 是否强制绑定动态口令 */
	private Boolean totpForceBind;
	/** 是否允许自助绑定 */
	private Boolean totpAllowSelfBind;
	/** 是否允许解绑 */
	private Boolean totpAllowUnbind;
	/** 会话超时时间(分钟) */
	private Integer sessionTimeoutMinutes;
	/** 最大会话数 */
	private Integer sessionMaxSessions;
	/** 是否单点登录 */
	private Boolean sessionSingleSignOn;
	/** 创建人 */
	private String createUser;
	/** 创建时间 */
	private java.util.Date createTime;
	/** 修改人 */
	private String updateUser;
	/** 修改时间 */
	private java.util.Date updateTime;

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
	}
}
