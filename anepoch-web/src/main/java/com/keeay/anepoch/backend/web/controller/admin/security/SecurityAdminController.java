package com.keeay.anepoch.backend.web.controller.admin.security;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.base.commons.exception.BizException;
import com.keeay.anepoch.backend.biz.securityiprule.SecurityIpRuleBiz;
import com.keeay.anepoch.backend.biz.securityiprule.bo.SecurityIpRuleBo;
import com.keeay.anepoch.backend.biz.securityloginsetting.SecurityLoginSettingBiz;
import com.keeay.anepoch.backend.biz.securityloginsetting.bo.SecurityLoginSettingBo;
import com.keeay.anepoch.backend.commons.context.UserContext;
import com.keeay.anepoch.backend.web.controller.admin.common.PageResponse;
import com.keeay.anepoch.backend.web.controller.admin.common.WebDateUtils;
import com.keeay.anepoch.backend.web.controller.admin.security.request.IpRuleSaveRequest;
import com.keeay.anepoch.backend.web.controller.admin.security.request.LoginSecuritySettingRequest;
import com.keeay.anepoch.backend.web.controller.admin.security.response.IpRuleItemResponse;
import com.keeay.anepoch.backend.web.controller.admin.security.response.LoginSecuritySettingResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 系统管理-安全设置接口，路径与字段对齐 anepoch-fe /api/admin/security
 *
 * @author pany
 */
@RestController
@RequestMapping("api/admin/security")
public class SecurityAdminController {

    /**
     * 白名单规则类型
     */
    private static final String RULE_TYPE_WHITELIST = "whitelist";

    /**
     * 黑名单规则类型
     */
    private static final String RULE_TYPE_BLACKLIST = "blacklist";

    /**
     * IP 或 CIDR 网段格式：IPv4 或 IPv4/CIDR
     */
    private static final String IP_VALUE_REGEX = "^(?:\\d{1,3}\\.){3}\\d{1,3}(?:\\/\\d{1,2})?$";

    /**
     * 登录安全设置单行固定id
     */
    private static final Long SETTING_ID = 1L;

    /**
     * 密码复杂度分隔符
     */
    private static final String COMPLEXITY_SEPARATOR = ",";

    @Resource
    private SecurityLoginSettingBiz securityLoginSettingBiz;
    @Resource
    private SecurityIpRuleBiz securityIpRuleBiz;

    /**
     * 查询登录安全设置
     */
    @GetMapping("login-settings")
    public LoginSecuritySettingResponse fetchLoginSettings() {
        return toLoginSettingResponse(securityLoginSettingBiz.fetchSetting());
    }

    /**
     * 保存登录安全设置
     */
    @PutMapping("login-settings")
    public void saveLoginSettings(@RequestBody LoginSecuritySettingRequest request) {
        securityLoginSettingBiz.saveSetting(buildSettingBo(request));
    }

    /**
     * 分页查询 IP 规则
     */
    @GetMapping("ip-rules/page")
    public PageResponse<IpRuleItemResponse> pageIpRules(@RequestParam String ruleType,
                                                        @RequestParam(required = false) String keyword,
                                                        @RequestParam(required = false) Integer enabled,
                                                        @RequestParam(defaultValue = "1") Integer page,
                                                        @RequestParam(defaultValue = "10") Integer pageSize) {
        SecurityIpRuleBo queryBo = new SecurityIpRuleBo();
        queryBo.setCurrentPage(page.longValue());
        queryBo.setPageSize(pageSize.longValue());
        queryBo.setRuleType(checkRuleType(ruleType));
        if (StringUtils.isNotBlank(keyword)) {
            queryBo.setKeyword(keyword.trim());
        }
        if (Objects.nonNull(enabled)) {
            queryBo.setEnabled(enabled);
        }
        CommonPage<SecurityIpRuleBo> pageResult = securityIpRuleBiz.pageList(queryBo);
        List<IpRuleItemResponse> responseList = pageResult.getDataList().stream()
                .map(this::toRuleResponse)
                .collect(Collectors.toList());
        return PageResponse.of(responseList, pageResult.getTotalCount());
    }

    /**
     * 新增 IP 规则
     */
    @PostMapping("ip-rules/add")
    public void addIpRule(@RequestBody IpRuleSaveRequest request) {
        securityIpRuleBiz.add(buildRuleBo(request, false));
    }

    /**
     * 编辑 IP 规则
     */
    @PutMapping("ip-rules/editById")
    public void editIpRule(@RequestBody IpRuleSaveRequest request) {
        if (Objects.isNull(request.getId())) {
            throw new BizException("IP规则id不能为空");
        }
        securityIpRuleBiz.editById(buildRuleBo(request, true));
    }

    /**
     * 删除 IP 规则
     */
    @DeleteMapping("ip-rules/remove")
    public void removeIpRule(@RequestParam Long id) {
        securityIpRuleBiz.removeById(id);
    }

    private SecurityLoginSettingBo buildSettingBo(LoginSecuritySettingRequest request) {
        SecurityLoginSettingBo bo = new SecurityLoginSettingBo();
        bo.setId(SETTING_ID);
        if (Objects.nonNull(request.getPassword())) {
            LoginSecuritySettingRequest.Password password = request.getPassword();
            bo.setPasswordMinLength(password.getMinLength());
            bo.setPasswordExpireDays(password.getExpireDays());
            bo.setPasswordComplexity(joinComplexity(password.getComplexity()));
            bo.setPasswordProhibitReuse(password.getProhibitReuse());
            bo.setPasswordReuseCount(password.getReuseCount());
        }
        if (Objects.nonNull(request.getLockout())) {
            LoginSecuritySettingRequest.Lockout lockout = request.getLockout();
            bo.setLockoutEnabled(lockout.getEnabled());
            bo.setLockoutMaxFailCount(lockout.getMaxFailCount());
            bo.setLockoutLockMinutes(lockout.getLockMinutes());
        }
        if (Objects.nonNull(request.getTotp())) {
            LoginSecuritySettingRequest.Totp totp = request.getTotp();
            bo.setTotpEnabled(totp.getEnabled());
            bo.setTotpForceBind(totp.getForceBind());
            bo.setTotpAllowSelfBind(totp.getAllowSelfBind());
            bo.setTotpAllowUnbind(totp.getAllowUnbind());
        }
        if (Objects.nonNull(request.getSession())) {
            LoginSecuritySettingRequest.Session session = request.getSession();
            bo.setSessionTimeoutMinutes(session.getTimeoutMinutes());
            bo.setSessionMaxSessions(session.getMaxSessions());
            bo.setSessionSingleSignOn(session.getSingleSignOn());
        }
        if (Objects.nonNull(request.getLogin())) {
            LoginSecuritySettingRequest.Login login = request.getLogin();
            bo.setSmsLoginEnabled(login.getSmsEnabled());
            bo.setGeetestEnabled(login.getGeetestEnabled());
        }
        bo.setUpdateUser(UserContext.getUser().getUserName());
        bo.setUpdateTime(new Date());
        return bo;
    }

    private SecurityIpRuleBo buildRuleBo(IpRuleSaveRequest request, boolean edit) {
        String value = StringUtils.trim(request.getValue());
        if (StringUtils.isBlank(value)) {
            throw new BizException("IP规则值不能为空");
        }
        if (!value.matches(IP_VALUE_REGEX)) {
            throw new BizException("IP规则值格式不正确");
        }
        SecurityIpRuleBo bo = new SecurityIpRuleBo();
        bo.setId(request.getId());
        bo.setIpValue(value);
        bo.setRuleType(checkRuleType(request.getType()));
        //未传enabled时默认启用
        bo.setEnabled(Objects.isNull(request.getEnabled()) || Boolean.TRUE.equals(request.getEnabled()) ? 1 : 0);
        bo.setRemark(request.getRemark());
        if (edit) {
            bo.setUpdateUser(UserContext.getUser().getUserName());
            bo.setUpdateTime(new Date());
        } else {
            bo.setCreateUser(UserContext.getUser().getUserName());
            bo.setCreateTime(new Date());
        }
        return bo;
    }

    private String checkRuleType(String ruleType) {
        if (StringUtils.isBlank(ruleType)) {
            throw new BizException("规则类型不能为空");
        }
        String type = StringUtils.trim(ruleType);
        if (!StringUtils.equalsAny(type, RULE_TYPE_WHITELIST, RULE_TYPE_BLACKLIST)) {
            throw new BizException("规则类型仅支持whitelist/blacklist");
        }
        return type;
    }

    private String joinComplexity(List<String> complexity) {
        if (CollectionUtils.isEmpty(complexity)) {
            return null;
        }
        return complexity.stream()
                .filter(StringUtils::isNotBlank)
                .map(StringUtils::trim)
                .collect(Collectors.joining(COMPLEXITY_SEPARATOR));
    }

    private List<String> splitComplexity(String complexity) {
        if (StringUtils.isBlank(complexity)) {
            return Collections.emptyList();
        }
        return Arrays.stream(StringUtils.split(complexity, COMPLEXITY_SEPARATOR))
                .map(StringUtils::trim)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toList());
    }

    private LoginSecuritySettingResponse toLoginSettingResponse(SecurityLoginSettingBo bo) {
        LoginSecuritySettingResponse response = new LoginSecuritySettingResponse();
        LoginSecuritySettingResponse.Password password = new LoginSecuritySettingResponse.Password();
        password.setMinLength(bo.getPasswordMinLength());
        password.setExpireDays(bo.getPasswordExpireDays());
        password.setComplexity(splitComplexity(bo.getPasswordComplexity()));
        password.setProhibitReuse(bo.getPasswordProhibitReuse());
        password.setReuseCount(bo.getPasswordReuseCount());
        response.setPassword(password);
        LoginSecuritySettingResponse.Lockout lockout = new LoginSecuritySettingResponse.Lockout();
        lockout.setEnabled(bo.getLockoutEnabled());
        lockout.setMaxFailCount(bo.getLockoutMaxFailCount());
        lockout.setLockMinutes(bo.getLockoutLockMinutes());
        response.setLockout(lockout);
        LoginSecuritySettingResponse.Totp totp = new LoginSecuritySettingResponse.Totp();
        totp.setEnabled(bo.getTotpEnabled());
        totp.setForceBind(bo.getTotpForceBind());
        totp.setAllowSelfBind(bo.getTotpAllowSelfBind());
        totp.setAllowUnbind(bo.getTotpAllowUnbind());
        response.setTotp(totp);
        LoginSecuritySettingResponse.Session session = new LoginSecuritySettingResponse.Session();
        session.setTimeoutMinutes(bo.getSessionTimeoutMinutes());
        session.setMaxSessions(bo.getSessionMaxSessions());
        session.setSingleSignOn(bo.getSessionSingleSignOn());
        response.setSession(session);
        LoginSecuritySettingResponse.Login login = new LoginSecuritySettingResponse.Login();
        login.setSmsEnabled(bo.getSmsLoginEnabled());
        login.setGeetestEnabled(bo.getGeetestEnabled());
        response.setLogin(login);
        return response;
    }

    private IpRuleItemResponse toRuleResponse(SecurityIpRuleBo bo) {
        IpRuleItemResponse response = new IpRuleItemResponse();
        response.setId(bo.getId());
        response.setValue(bo.getIpValue());
        response.setType(bo.getRuleType());
        response.setEnabled(Objects.nonNull(bo.getEnabled()) && bo.getEnabled() == 1);
        response.setRemark(bo.getRemark());
        response.setCreatedAt(WebDateUtils.format(bo.getCreateTime()));
        return response;
    }
}
