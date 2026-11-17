package com.keeay.anepoch.backend.commons.context;

import lombok.Data;

/**
 * 登录用户上下文对象
 */
@Data
public class LoginUser {

    /** 用户编码 */
    private String userCode;

    /** 用户名 */
    private String userName;
}
