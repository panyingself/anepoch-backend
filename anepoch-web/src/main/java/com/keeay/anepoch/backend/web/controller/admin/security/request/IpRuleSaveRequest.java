package com.keeay.anepoch.backend.web.controller.admin.security.request;

import lombok.Data;

import java.io.Serializable;

/**
 * IP 规则新增/编辑请求，字段对齐前端 IpRulePayload
 *
 * @author pany
 */
@Data
public class IpRuleSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，编辑时必填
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
}
