package com.keeay.anepoch.backend.web.controller.admin.dept.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织成员新增请求，字段对齐前端 DeptMember
 *
 * @author pany
 */
@Data
public class DeptMemberSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 成员姓名
     */
    private String name;

    /**
     * 岗位（持久化到用户备注字段）
     */
    private String position;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 状态：1 在职 0 离职
     */
    private Integer status;
}
