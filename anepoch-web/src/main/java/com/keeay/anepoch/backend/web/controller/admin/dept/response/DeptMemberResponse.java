package com.keeay.anepoch.backend.web.controller.admin.dept.response;

import lombok.Data;

import java.io.Serializable;

/**
 * 组织成员列表项，字段对齐前端 DeptMember
 *
 * @author pany
 */
@Data
public class DeptMemberResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
     */
    private Long id;

    /**
     * 所属组织 id
     */
    private Long deptId;

    /**
     * 成员姓名
     */
    private String name;

    /**
     * 岗位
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
