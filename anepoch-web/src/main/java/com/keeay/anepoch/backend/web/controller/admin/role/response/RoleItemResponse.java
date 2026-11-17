package com.keeay.anepoch.backend.web.controller.admin.role.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色列表项，字段对齐前端 RoleItem
 *
 * @author pany
 */
@Data
public class RoleItemResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色编码
     */
    private String code;

    /**
     * 描述/备注
     */
    private String description;

    /**
     * 状态：1 启用 0 禁用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private String createdAt;
}
