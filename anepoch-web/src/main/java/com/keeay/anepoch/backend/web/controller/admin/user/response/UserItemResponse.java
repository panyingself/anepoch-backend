package com.keeay.anepoch.backend.web.controller.admin.user.response;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 用户列表项，字段对齐前端 UserItem
 *
 * @author pany
 */
@Data
public class UserItemResponse implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 主键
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

    /**
     * 创建时间
     */
    private String createdAt;
}
