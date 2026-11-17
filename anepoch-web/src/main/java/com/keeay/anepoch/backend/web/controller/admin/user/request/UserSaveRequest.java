package com.keeay.anepoch.backend.web.controller.admin.user.request;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户新增/编辑请求，字段对齐前端 UserPayload
 *
 * @author pany
 */
@Data
public class UserSaveRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键，编辑时必填
     */
    private Long id;

    /**
     * 登录名
     */
    private String username;

    /**
     * 昵称/姓名
     */
    private String nickname;

    /**
     * 邮箱
     */
    private String email;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 所属组织名称
     */
    private String dept;

    /**
     * 关联角色 id 集合
     */
    private List<Long> roleIds;

    /**
     * 状态：1 启用 0 禁用
     */
    private Integer status;
}
