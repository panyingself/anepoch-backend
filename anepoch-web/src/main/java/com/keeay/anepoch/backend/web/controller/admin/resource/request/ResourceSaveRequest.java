package com.keeay.anepoch.backend.web.controller.admin.resource.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 资源新增/编辑请求，字段对齐前端 ResourcePayload
 *
 * @author pany
 */
@Data
public class ResourceSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，编辑时必填
     */
    private Long id;

    /**
     * 上级资源 id，根节点为 null
     */
    private Long parentId;

    /**
     * 资源类型：catalog 目录 / menu 菜单 / button 按钮 / api 接口
     */
    private String type;

    /**
     * 资源名称
     */
    private String name;

    /**
     * 权限编码，如 admin:user:create
     */
    private String code;

    /**
     * 目录/菜单为路由路径，接口为请求路径描述
     */
    private String path;

    /**
     * 同级排序
     */
    private Integer sort;

    /**
     * 状态：1 启用 0 禁用（菜单表暂无状态列，保留字段对齐前端）
     */
    private Integer status;
}
