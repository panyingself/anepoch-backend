package com.keeay.anepoch.backend.web.controller.admin.dept.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 组织树节点，字段对齐前端 DeptNode
 *
 * @author pany
 */
@Data
public class DeptNodeResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 上级组织 id，根节点为 null
     */
    private Long parentId;

    /**
     * 组织名称
     */
    private String name;

    /**
     * 组织编码
     */
    private String code;

    /**
     * 负责人
     */
    private String leader;

    /**
     * 联系电话
     */
    private String phone;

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
     * 子组织
     */
    private List<DeptNodeResponse> children;
}
