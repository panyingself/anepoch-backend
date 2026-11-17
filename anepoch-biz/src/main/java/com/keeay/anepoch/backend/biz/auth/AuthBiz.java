package com.keeay.anepoch.backend.biz.auth;

import java.util.Map;

/**
 * 认证业务：账密 / 短信 / 滑动拼图 / TOTP
 */
public interface AuthBiz {

    /** 账密登录，返回 { token, user {...}, needTotp(boolean) } */
    Map<String, Object> loginByPassword(String username, String password);

    /** 发送短信验证码（当前开发环境直接把验证码打日志） */
    Map<String, Object> sendSmsCode(String phone);

    /** 短信验证码登录 */
    Map<String, Object> loginBySms(String phone, String smsCode);

    /** 获取滑动拼图：返回 { session, backgroundBase64, pieceBase64, width, height } */
    Map<String, Object> getCaptcha();

    /** 校验滑动拼图，成功后返回一个 captchaSession 供后续账密登录透传（本次开发简化：直接返回 ok） */
    boolean verifyCaptcha(String session, int offsetX);

    /** 生成 TOTP 绑定信息（新密钥 + QR URL） */
    Map<String, Object> setupTotp(String username);

    /** 绑定启用 TOTP */
    Map<String, Object> enableTotp(String username, int totpCode);

    /** 账密 + TOTP 二次验证登录 */
    Map<String, Object> loginWithTotp(String username, String password, int totpCode);

    /** 校验 token 是否有效，解析出 userCode */
    String resolveToken(String token);
}
