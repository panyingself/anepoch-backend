package com.keeay.anepoch.backend.commons.model;

import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/** 验证码/会话临时表：短信验证码 + 滑动拼图 session 共用 */
@Data
public class VerificationCode implements Serializable {
    private Long id;
    /** SMS / CAPTCHA */
    private String bizType;
    /** 手机号 / 会话 key */
    private String target;
    /** 验证码或会话 token */
    private String code;
    /** 扩展 JSON（滑动拼图存 target_x / piece_base64 等） */
    private String ext;
    private Date expireTime;
    private Date createdAt;
}
