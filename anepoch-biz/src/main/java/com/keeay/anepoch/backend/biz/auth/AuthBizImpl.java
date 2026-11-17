package com.keeay.anepoch.backend.biz.auth;

import com.google.common.collect.Lists;
import com.keeay.anepoch.backend.commons.auth.JwtUtil;
import com.keeay.anepoch.backend.commons.auth.TotpUtil;
import com.keeay.anepoch.backend.commons.model.UserInfo;
import com.keeay.anepoch.backend.commons.model.UserRoleInfo;
import com.keeay.anepoch.backend.commons.model.VerificationCode;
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

    private final BCryptPasswordEncoder bcrypt = new BCryptPasswordEncoder();

    // ============================ 账密登录 ============================
    @Override
    public Map<String, Object> loginByPassword(String username, String password) {
        return loginByPassword(username, password, null, null, null);
    }

    /** 带极验前置守卫的账密登录（极验三参任一为空则跳过极验校验） */
    public Map<String, Object> loginByPassword(String username, String password,
                                                String geetestChallenge, String geetestValidate, String geetestSeccode) {
        // 极验校验：只要三个参数全非空就先过一遍
        if (StringUtils.isNotBlank(geetestChallenge)
                && StringUtils.isNotBlank(geetestValidate)
                && StringUtils.isNotBlank(geetestSeccode)) {
            if (!geeTestService.validate(geetestChallenge, geetestValidate, geetestSeccode)) {
                throw new IllegalArgumentException("极验行为验证失败");
            }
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
        if (Boolean.TRUE.equals(u.getTotpEnabled())) {
            Map<String, Object> m = new HashMap<>();
            m.put("needTotp", true);
            m.put("hint", "该账号已启用 FreeOTP 二次验证");
            return m;
        }
        return issueLoginResult(u);
    }

    /** 发送短信验证码（开发环境直接把验证码打日志） */
    @Override
    public Map<String, Object> sendSmsCode(String phone) {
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

    @Override
    public Map<String, Object> loginBySms(String phone, String smsCode) {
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
        UserInfo u = findUserByLoginName(username);
        if (u == null) throw new IllegalArgumentException("用户名或密码错误");
        if (!bcrypt.matches(password, u.getLoginPwd())) {
            throw new IllegalArgumentException("用户名或密码错误");
        }
        if (!Boolean.TRUE.equals(u.getTotpEnabled()) || StringUtils.isBlank(u.getTotpSecret())) {
            throw new IllegalArgumentException("该账号未启用 TOTP");
        }
        if (!TotpUtil.verify(u.getTotpSecret(), totpCode)) {
            throw new IllegalArgumentException("TOTP 验证码错误");
        }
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

    private Map<String, Object> issueLoginResult(UserInfo u) {
        Set<String> roleCodes = loadRoleCodes(u.getUserCode());
        Map<String, Object> extras = new HashMap<>();
        extras.put("roles", Lists.newArrayList(roleCodes));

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
