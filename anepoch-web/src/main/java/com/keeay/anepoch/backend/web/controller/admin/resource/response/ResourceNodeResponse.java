package com.keeay.anepoch.backend.web.controller.admin.resource.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 资源树节点，字段对齐前端 ResourceNode
 *
 * @author pany
 */
@Data
public class ResourceNodeResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 上级资源 id，根节点为 null
     */
    private Long parentId;

    /**
     * 资源类型：catalog / menu / button / api
     */
    private String type;

    /**
     * 资源名称
     */
    private String name;

    /**
     * 权限编码
     */
    private String code;

    /**
     * 路由路径或真实请求路径
     */
    private String path;

    /**
     * 接口请求方法：GET/POST/PUT/DELETE，仅按钮/接口资源使用
     */
    private String httpMethod;

    /**
     * 同级排序
     */
    private Integer sort;

    /**
     * 状态：1 启用 0 禁用
     */
    private Integer status;

    /**
     * 创建时间
     */
    private String createdAt;

    /**
     * 子资源
     */
    private List<ResourceNodeResponse> children;
}
