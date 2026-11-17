package com.keeay.anepoch.backend.web.controller.admin.role.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 角色新增/编辑请求，字段对齐前端 RolePayload
 *
 * @author pany
 */
@Data
public class RoleSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，编辑时必填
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
}
