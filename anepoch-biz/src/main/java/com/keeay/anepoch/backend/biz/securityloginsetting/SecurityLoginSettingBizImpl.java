package com.keeay.anepoch.backend.biz.securityloginsetting;

import com.keeay.anepoch.base.commons.monitor.BaseBizTemplate;
import com.keeay.anepoch.base.commons.utils.ConditionUtils;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import com.keeay.anepoch.backend.biz.securityloginsetting.bo.SecurityLoginSettingBo;
import com.keeay.anepoch.backend.biz.securityloginsetting.converter.SecurityLoginSettingBoConverter;
import com.keeay.anepoch.backend.commons.context.UserContext;
import com.keeay.anepoch.backend.commons.model.SecurityLoginSetting;
import com.keeay.anepoch.backend.service.service.securityloginsetting.SecurityLoginSettingService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Date;
import java.util.Objects;

/**
 * @author pany
 */
@Service
@Slf4j
public class SecurityLoginSettingBizImpl implements SecurityLoginSettingBiz {
    /**
     * 登录安全设置单行固定id
     */
    private static final Long SETTING_ID = 1L;
    /**
     * 默认密码最小长度
     */
    private static final Integer DEFAULT_PASSWORD_MIN_LENGTH = 8;
    /**
     * 默认密码有效期(天)
     */
    private static final Integer DEFAULT_PASSWORD_EXPIRE_DAYS = 90;
    /**
     * 默认密码复杂度
     */
    private static final String DEFAULT_PASSWORD_COMPLEXITY = "upper,lower,digit";
    /**
     * 默认允许重复使用的历史密码个数
     */
    private static final Integer DEFAULT_PASSWORD_REUSE_COUNT = 5;
    /**
     * 默认最大登录失败次数
     */
    private static final Integer DEFAULT_LOCKOUT_MAX_FAIL_COUNT = 5;
    /**
     * 默认锁定时长(分钟)
     */
    private static final Integer DEFAULT_LOCKOUT_LOCK_MINUTES = 30;
    /**
     * 默认会话超时时间(分钟)
     */
    private static final Integer DEFAULT_SESSION_TIMEOUT_MINUTES = 120;
    /**
     * 默认最大会话数
     */
    private static final Integer DEFAULT_SESSION_MAX_SESSIONS = 1;

    @Resource
    private SecurityLoginSettingService securityLoginSettingService;

    /**
     * 查询登录安全设置，无记录时写入默认值
     *
     * @return 登录安全设置
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public SecurityLoginSettingBo fetchSetting() {
        log.info("fetchSetting biz start");
        return new BaseBizTemplate<SecurityLoginSettingBo>() {
            @Override
            protected SecurityLoginSettingBo process() {
                SecurityLoginSetting fromDb = securityLoginSettingService.getDetailById(SETTING_ID);
                if (Objects.isNull(fromDb)) {
                    //单行配置不存在时写入默认值
                    fromDb = buildDefaultSetting();
                    securityLoginSettingService.insert(fromDb);
                }
                return JsonMoreUtils.toBean(JsonMoreUtils.toJson(fromDb), SecurityLoginSettingBo.class);
            }
        }.execute();
    }

    /**
     * 保存登录安全设置（单行更新）
     *
     * @param settingBo settingBo
     * @return success true orElse false
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveSetting(SecurityLoginSettingBo settingBo) {
        log.info("saveSetting biz start, settingBo : {}", settingBo);
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(settingBo), "settingBo is null");
            }

            @Override
            protected Boolean process() {
                SecurityLoginSetting waitToUpdate = SecurityLoginSettingBoConverter.convertToSecurityLoginSetting(settingBo);
                waitToUpdate.setId(SETTING_ID);
                return securityLoginSettingService.update(waitToUpdate);
            }
        }.execute();
    }

    private SecurityLoginSetting buildDefaultSetting() {
        SecurityLoginSetting setting = new SecurityLoginSetting();
        setting.setId(SETTING_ID);
        setting.setSmsLoginEnabled(Boolean.TRUE);
        setting.setGeetestEnabled(Boolean.TRUE);
        setting.setPasswordMinLength(DEFAULT_PASSWORD_MIN_LENGTH);
        setting.setPasswordExpireDays(DEFAULT_PASSWORD_EXPIRE_DAYS);
        setting.setPasswordComplexity(DEFAULT_PASSWORD_COMPLEXITY);
        setting.setPasswordProhibitReuse(Boolean.TRUE);
        setting.setPasswordReuseCount(DEFAULT_PASSWORD_REUSE_COUNT);
        setting.setLockoutEnabled(Boolean.TRUE);
        setting.setLockoutMaxFailCount(DEFAULT_LOCKOUT_MAX_FAIL_COUNT);
        setting.setLockoutLockMinutes(DEFAULT_LOCKOUT_LOCK_MINUTES);
        setting.setTotpEnabled(Boolean.TRUE);
        setting.setTotpForceBind(Boolean.FALSE);
        setting.setTotpAllowSelfBind(Boolean.TRUE);
        setting.setTotpAllowUnbind(Boolean.FALSE);
        setting.setSessionTimeoutMinutes(DEFAULT_SESSION_TIMEOUT_MINUTES);
        setting.setSessionMaxSessions(DEFAULT_SESSION_MAX_SESSIONS);
        setting.setSessionSingleSignOn(Boolean.TRUE);
        String userName = UserContext.getUser().getUserName();
        Date now = new Date();
        setting.setCreateUser(userName);
        setting.setCreateTime(now);
        setting.setUpdateUser(userName);
        setting.setUpdateTime(now);
        return setting;
    }
}
