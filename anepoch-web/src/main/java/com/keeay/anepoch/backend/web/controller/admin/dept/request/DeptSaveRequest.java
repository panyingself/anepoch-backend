package com.keeay.anepoch.backend.web.controller.admin.dept.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织新增/编辑请求，字段对齐前端 DeptPayload
 *
 * @author pany
 */
@Data
public class DeptSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，编辑时必填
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
     * 负责人（当前数据库表无对应列，暂不持久化）
     */
    private String leader;

    /**
     * 联系电话（当前数据库表无对应列，暂不持久化）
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
}
