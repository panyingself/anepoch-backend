package com.keeay.anepoch.backend.biz.auth;

import com.google.common.collect.Lists;
import com.keeay.anepoch.backend.commons.auth.JwtUtil;
import com.keeay.anepoch.backend.commons.auth.TotpUtil;
import com.keeay.anepoch.backend.commons.model.UserInfo;
import com.keeay.anepoch.backend.commons.model.UserRoleInfo;
import com.keeay.anepoch.backend.commons.model.VerificationCode;
import com.keeay.anepoch.backend.biz.securityloginsetting.SecurityLoginSettingBiz;
import com.keeay.anepoch.backend.biz.securityloginsetting.bo.SecurityLoginSettingBo;
import com.keeay.anepoch.backend.service.dao.roleinfo.RoleInfoMapper;
import com.keeay.anepoch.backend.service.dao.userinfo.UserInfoMapper;
import com.keeay.anepoch.backend.service.dao.userroleinfo.UserRoleInfoMapper;
import com.keeay.anepoch.backend.service.dao.verification.VerificationCodeMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.List;

/**
 * 统一认证业务实现。
 *
 * <p>开发环境说明：</p>
 * <ul>
 *   <li>短信：不会真的发，验证码直接打日志，前端控制台也能看到</li>
 *   <li>极验行为验证 v3：开发环境用极验官方 demo 凭证，生产环境替换 captchaId/captchaKey</li>
 * </ul>
 */
@Service
@Slf4j
public class AuthBizImpl implements AuthBiz {

    @Resource
    private UserInfoMapper userInfoMapper;
    @Resource
    private VerificationCodeMapper verificationCodeMapper;
    @Resource
    private UserRoleInfoMapper userRoleInfoMapper;
    @Resource
    private RoleInfoMapper roleInfoMapper;
    @Resource
    private GeeTestService geeTestService;
    @Resource
    private SecurityLoginSettingBiz securityLoginSettingBiz;

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    // ============================ 账密登录 ============================
    @Override
    public Map<String, Object> loginByPassword(String username, String password) {
        return loginByPassword(username, password, null, null, null);
    }

    /** 带极验前置守卫的账密登录（极验是否必填由用户中台登录安全配置决定） */
    public Map<String, Object> loginByPassword(String username, String password,
                                                String geetestChallenge, String geetestValidate, String geetestSeccode) {
        return loginByPassword(username, password, geetestChallenge, geetestValidate, geetestSeccode, null);
    }

    /**
     * 账密 + 极验 + 短信验证码一体化登录。
     *
     * <p>是否校验极验、是否必须携带短信验证码，均以用户中台「登录安全」配置为准；
     * 短信验证码校验使用账号在用户中台绑定的手机号，无需前端传入手机号。</p>
     */
    public Map<String, Object> loginByPassword(String username, String password,
                                                String geetestChallenge, String geetestValidate, String geetestSeccode,
                                                String smsCode) {
        // 读取用户中台登录安全配置：极验、短信、动态口令开关均以此为准
        SecurityLoginSettingBo setting = loadLoginSetting();

        // 极验行为验证：中台启用极验时必须携带并通过三参校验；关闭时直接跳过
        boolean geetestEnabled = Boolean.TRUE.equals(setting.getGeetestEnabled());
        if (geetestEnabled) {
            if (StringUtils.isBlank(geetestChallenge)
                    || StringUtils.isBlank(geetestValidate)
                    || StringUtils.isBlank(geetestSeccode)) {
                log.warn("账密登录被拒绝：中台已启用极验但未携带验证参数 username={}", username);
                throw new IllegalArgumentException("请先完成极验行为验证");
            }
            if (!geeTestService.validate(geetestChallenge, geetestValidate, geetestSeccode)) {
                log.warn("账密登录被拒绝：极验行为验证失败 username={}", username);
                throw new IllegalArgumentException("极验行为验证失败");
            }
            log.info("账密登录：极验行为验证通过 username={}", username);
        } else {
            log.info("账密登录：中台未启用极验，跳过行为验证 username={}", username);
        }

        UserInfo u = findUserByLoginName(username);
        if (u == null) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(u.getActiveStatus())) {
            throw new IllegalArgumentException("账号已停用，请联系管理员");
        }
        if (StringUtils.isBlank(password) || !bcrypt.matches(password, u.getLoginPwd())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        // 短信验证码：中台开启短信登录时，账密登录必须同时通过账号绑定手机号的短信校验
        if (Boolean.TRUE.equals(setting.getSmsLoginEnabled())) {
            if (StringUtils.isBlank(smsCode)) {
                log.warn("账密登录被拒绝：中台已启用短信登录但未提交验证码 username={}", username);
                throw new IllegalArgumentException("请输入短信验证码");
            }
            String boundPhone = StringUtils.trim(u.getPhone());
            if (StringUtils.isBlank(boundPhone)) {
                log.warn("账密登录被拒绝：账号未绑定手机号 username={}", username);
                throw new IllegalArgumentException("该账号未绑定手机号，无法使用短信验证");
            }
            VerificationCode vc = verificationCodeMapper.findActive("SMS", boundPhone, new Date());
            if (vc == null || !vc.getCode().equals(StringUtils.trim(smsCode))) {
                log.warn("账密登录被拒绝：短信验证码错误或已过期 username={} phone={}", username, boundPhone);
                throw new IllegalArgumentException("短信验证码错误或已过期");
            }
            // 验证通过后立即失效，防止重复使用
            verificationCodeMapper.deleteByBizAndTarget("SMS", boundPhone);
            log.info("账密登录：短信验证码校验通过 username={} phone={}", username, boundPhone);
        } else {
            log.info("账密登录：中台未启用短信登录，跳过短信校验 username={}", username);
        }
        // 双因素认证：仅当「中台启用」且「用户已绑定」时才进入 OTP 二次验证
        if (Boolean.TRUE.equals(setting.getTotpEnabled()) && Boolean.TRUE.equals(u.getTotpEnabled())) {
            log.info("账密登录通过，进入 TOTP 二次验证 username={}", username);
            Map<String, Object> m = new HashMap<>();
            m.put("needTotp", true);
            m.put("hint", "该账号已启用 FreeOTP 二次验证");
            return m;
        }
        if (Boolean.TRUE.equals(u.getTotpEnabled())) {
            log.info("中台已关闭双因素认证，忽略用户个人 TOTP 设置 username={}", username);
        }
        log.info("账密登录成功（无需二次验证） username={}", username);
        return issueLoginResult(u);
    }

    /** 发送短信验证码（开发环境直接把验证码打日志） */
    @Override
    public Map<String, Object> sendSmsCode(String phone) {
        // 短信登录开关来自用户中台登录安全配置
        SecurityLoginSettingBo setting = loadLoginSetting();
        if (!Boolean.TRUE.equals(setting.getSmsLoginEnabled())) {
            log.warn("短信验证码发送被拒绝：中台未启用短信登录 phone={}", phone);
            throw new IllegalArgumentException("用户中台未启用短信验证码登录");
        }
        if (StringUtils.isBlank(phone) || !phone.matches("^1\\d{10}$")) {
            throw new IllegalArgumentException("请输入有效的手机号");
        }
        UserInfo u = findUserByPhone(phone);
        if (u == null) {
            throw new IllegalArgumentException("该手机号未绑定账号");
        }
        String code = String.format("%06d", new Random().nextInt(1_000_000));
        Date expire = new Date(System.currentTimeMillis() + 5 * 60 * 1000L);
        VerificationCode vc = new VerificationCode();
        vc.setBizType("SMS");
        vc.setTarget(phone);
        vc.setCode(code);
        vc.setExpireTime(expire);
        verificationCodeMapper.deleteByBizAndTarget("SMS", phone);
        verificationCodeMapper.insert(vc);

        log.info("【开发环境】模拟短信下发 phone={} code={}", phone, code);
        Map<String, Object> m = new HashMap<>();
        m.put("expireMinutes", 5);
        m.put("devCode", code);
        return m;
    }

    /**
     * 按登录名向该账号在用户中台绑定的手机号发送短信验证码（登录页使用，无需前端输入手机号）。
     */
    public Map<String, Object> sendSmsCodeByUsername(String username) {
        if (StringUtils.isBlank(username)) {
            throw new IllegalArgumentException("请输入用户名");
        }
        UserInfo u = findUserByLoginName(StringUtils.trim(username));
        if (u == null) {
            log.warn("短信验证码发送被拒绝：用户名不存在 username={}", username);
            throw new IllegalArgumentException("用户名不存在");
        }
        if (StringUtils.isBlank(u.getPhone())) {
            log.warn("短信验证码发送被拒绝：账号未绑定手机号 username={}", username);
            throw new IllegalArgumentException("该账号未绑定手机号");
        }
        log.info("按用户名发送短信验证码 username={} phone={}", username, u.getPhone());
        return sendSmsCode(u.getPhone());
    }

    @Override
    public Map<String, Object> loginBySms(String phone, String smsCode) {
        // 短信登录开关来自用户中台登录安全配置
        SecurityLoginSettingBo setting = loadLoginSetting();
        if (!Boolean.TRUE.equals(setting.getSmsLoginEnabled())) {
            log.warn("短信登录被拒绝：中台未启用短信登录 phone={}", phone);
            throw new IllegalArgumentException("用户中台未启用短信验证码登录");
        }
        if (StringUtils.isBlank(phone) || StringUtils.isBlank(smsCode)) {
            throw new IllegalArgumentException("请输入手机号和验证码");
        }
        VerificationCode vc = verificationCodeMapper.findActive("SMS", phone, new Date());
        if (vc == null || !vc.getCode().equals(smsCode)) {
            throw new IllegalArgumentException("验证码错误或已过期");
        }
        verificationCodeMapper.deleteByBizAndTarget("SMS", phone);

        UserInfo u = findUserByPhone(phone);
        if (u == null || !Boolean.TRUE.equals(u.getActiveStatus())) {
            throw new IllegalArgumentException("账号不存在或已停用");
        }
        return issueLoginResult(u);
    }

    // ============================ 极验行为验证 v3 ============================
    @Override
    public Map<String, Object> getCaptcha() {
        // GeeTestService 内部自己处理 mock fallback，这里直接返回
        return geeTestService.register();
    }

    @Override
    public boolean verifyCaptcha(String session, int offsetX) {
        // 旧接口签名保留但不再使用，极验三参校验在 login 链路里做
        return false;
    }

    /** 极验独立校验（给 Controller 直接调的便捷方法） */
    public boolean geetestValidate(String challenge, String validate, String seccode) {
        return geeTestService.validate(challenge, validate, seccode);
    }

    // ============================ TOTP / FreeOTP ============================
    @Override
    public Map<String, Object> setupTotp(String username) {
        UserInfo u = findUserByLoginName(username);
        if (u == null) throw new IllegalArgumentException("用户不存在");
        com.warrenstrange.googleauth.GoogleAuthenticatorKey key = TotpUtil.generateKey();
        String secret = key.getKey();
        String qr = TotpUtil.buildQrUrl("AnEpoch", u.getLoginName(), secret);
        Map<String, Object> m = new HashMap<>();
        m.put("username", u.getLoginName());
        m.put("secret", secret);
        m.put("qrUrl", qr);
        return m;
    }

    @Override
    public Map<String, Object> enableTotp(String username, int totpCode) {
        UserInfo u = findUserByLoginName(username);
        if (u == null) throw new IllegalArgumentException("用户不存在");
        // 前端把新生成的 secret 提交过来（简单：此处固定用现有 secret，生产要设计好 setup → enable 流程）
        // 简化处理：直接用 DB 里已有的 totp_secret 验证并启用
        if (StringUtils.isBlank(u.getTotpSecret())) {
            throw new IllegalArgumentException("请先调用 /auth/totp/setup 获取密钥");
        }
        if (!TotpUtil.verify(u.getTotpSecret(), totpCode)) {
            throw new IllegalArgumentException("TOTP 验证失败");
        }
        u.setTotpEnabled(true);
        userInfoMapper.update(u);
        Map<String, Object> m = new HashMap<>();
        m.put("success", true);
        m.put("message", "TOTP 已启用，下次登录需要二次验证");
        return m;
    }

    @Override
    public Map<String, Object> loginWithTotp(String username, String password, int totpCode) {
        // 双因素认证总开关来自用户中台登录安全配置
        SecurityLoginSettingBo setting = loadLoginSetting();
        if (!Boolean.TRUE.equals(setting.getTotpEnabled())) {
            log.warn("TOTP 登录被拒绝：中台未启用双因素认证 username={}", username);
            throw new IllegalArgumentException("用户中台未启用双因素认证");
        }
        UserInfo u = findUserByLoginName(username);
        if (u == null) throw new IllegalArgumentException("用户名或密码错误");
        if (!bcrypt.matches(password, u.getLoginPwd())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(u.getTotpEnabled()) || StringUtils.isBlank(u.getTotpSecret())) {
            throw new IllegalArgumentException("该账号未启用 TOTP");
        }
        if (!TotpUtil.verify(u.getTotpSecret(), totpCode)) {
            log.warn("TOTP 登录被拒绝：动态码校验失败 username={}", username);
            throw new IllegalArgumentException("TOTP 验证码错误");
        }
        log.info("TOTP 二次验证通过，登录成功 username={}", username);
        return issueLoginResult(u);
    }

    @Override
    public String resolveToken(String token) {
        try {
            io.jsonwebtoken.Claims claims = JwtUtil.parse(token);
            Object code = claims.get("user_code");
            return code == null ? null : code.toString();
        } catch (Exception e) {
            return null;
        }
    }

    // ============================ 私有工具 ============================

    /**
     * 读取用户中台「登录安全」配置（单行配置；无记录时由 SecurityLoginSettingBiz 自动写入默认值）。
     */
    private SecurityLoginSettingBo loadLoginSetting() {
        SecurityLoginSettingBo setting = securityLoginSettingBiz.fetchSetting();
        log.info("读取登录安全配置：极验={}，短信登录={}，双因素认证={}",
                setting.getGeetestEnabled(), setting.getSmsLoginEnabled(), setting.getTotpEnabled());
        return setting;
    }

    private Map<String, Object> issueLoginResult(UserInfo u) {
        Set<String> roleCodes = loadRoleCodes(u.getUserCode());
        Map<String, Object> extras = new HashMap<>();
        extras.put("roles", Lists.newArrayList(roleCodes));
        // 写入展示名，接口鉴权拦截器填充 UserContext 时直接使用，避免每次请求再查用户表
        extras.put("user_name", u.getUserName());

        String token = JwtUtil.issue(u.getUserCode(), extras);

        Map<String, Object> user = new HashMap<>();
        user.put("id", u.getId());
        user.put("username", u.getLoginName());
        user.put("nickname", u.getUserName());
        user.put("phone", u.getPhone());
        user.put("email", u.getEmail());
        user.put("roles", Lists.newArrayList(roleCodes));

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("user", user);
        return result;
    }

    private Set<String> loadRoleCodes(String userCode) {
        Set<String> codes = new LinkedHashSet<>();
        UserRoleInfo uri = new UserRoleInfo();
        uri.setUserCode(userCode);
        List<UserRoleInfo> urs = userRoleInfoMapper.list(uri);
        for (UserRoleInfo r : urs) {
            if (StringUtils.isNotBlank(r.getRoleCodeList())) {
                for (String c : r.getRoleCodeList().split(",")) {
                    c = c.trim();
                    if (StringUtils.isNotBlank(c)) codes.add(c);
                }
            }
        }
        return codes;
    }

    private UserInfo findUserByLoginName(String loginName) {
        UserInfo q = new UserInfo();
        q.setLoginName(loginName);
        List<UserInfo> list = userInfoMapper.list(q);
        return list.isEmpty() ? null : list.get(0);
    }

    private UserInfo findUserByPhone(String phone) {
        UserInfo q = new UserInfo();
        q.setPhone(phone);
        List<UserInfo> list = userInfoMapper.list(q);
        return list.isEmpty() ? null : list.get(0);
    }
}
