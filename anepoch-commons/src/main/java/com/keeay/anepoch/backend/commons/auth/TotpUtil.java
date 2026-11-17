package com.keeay.anepoch.backend.commons.auth;

import com.warrenstrange.googleauth.GoogleAuthenticator;
import com.warrenstrange.googleauth.GoogleAuthenticatorKey;

/**
 * TOTP (RFC 6238) 工具类，兼容 FreeOTP / Google Authenticator。
 *
 * <p>底层使用 com.warrenstrange.googleauth.GoogleAuthenticator，默认 6 位、30s 时间窗。</p>
 */
public final class TotpUtil {

    private static final GoogleAuthenticator GA = new GoogleAuthenticator();

    /**
     * 生成一个新的共享密钥 + QRCode URL（展示给用户扫码）。
     */
    public static GoogleAuthenticatorKey generateKey() {
        return GA.createCredentials();
    }

    /**
     * 生成一个带完整 issuer/account 的 QR 链接（FreeOTP 扫描即可添加）。
     *   otpauth://totp/{issuer}:{account}?secret={secret}&issuer={issuer}
     */
    public static String buildQrUrl(String issuer, String account, String secret) {
        return String.format(
                "otpauth://totp/%s:%s?secret=%s&issuer=%s&algorithm=SHA1&digits=6&period=30",
                issuer, account, secret, issuer
        );
    }

    /** 验证 code 与 secret 是否匹配（允许前后 1 个时间窗口，容忍 30s 时钟漂移） */
    public static boolean verify(String secret, int code) {
        return GA.authorize(secret, code, 1);
    }

    private TotpUtil() {}
}
