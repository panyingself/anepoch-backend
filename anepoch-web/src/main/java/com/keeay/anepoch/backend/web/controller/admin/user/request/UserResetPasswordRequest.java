package com.keeay.anepoch.backend.web.controller.admin.user.request;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户重置密码请求
 *
 * @author pany
 */
@Data
public class UserResetPasswordRequest implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 用户主键
     */
    private Long id;

    /**
     * 新密码（明文，后端加密后入库）
     */
    private String password;
}
