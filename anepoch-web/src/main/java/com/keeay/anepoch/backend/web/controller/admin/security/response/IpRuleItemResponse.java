package com.keeay.anepoch.backend.web.controller.admin.security.response;

import lombok.Data;

import java.io.Serializable;

/**
 * IP 规则列表项，字段对齐前端 IpRuleItem
 *
 * @author pany
 */
@Data
public class IpRuleItemResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * IP 或 CIDR 网段
     */
    private String value;

    /**
     * 规则类型：whitelist 白名单 / blacklist 黑名单
     */
    private String type;

    /**
     * 是否启用
     */
    private Boolean enabled;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建时间
     */
    private String createdAt;
}
