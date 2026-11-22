package com.keeay.anepoch.backend.biz.securityiprule.bo;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

/**
 * @author pany
 */
@Data
public class SecurityIpRuleBo extends CommonPage implements Serializable {
	/** 主键id */
	private Long id;
	/** IP 或 CIDR 网段 */
	private String ipValue;
	/** 规则类型：whitelist 白名单 / blacklist 黑名单 */
	private String ruleType;
	/** 是否启用：1 启用 0 禁用 */
	private Integer enabled;
	/** 备注 */
	private String remark;
	/** 创建人 */
	private String createUser;
	/** 创建时间 */
	private java.util.Date createTime;
	/** 修改人 */
	private String updateUser;
	/** 修改时间 */
	private java.util.Date updateTime;
	/**
	 * 关键字：匹配 ip_value / remark
	 */
	private String keyword;

	@Override
	public String toString() {
		return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
	}
}
