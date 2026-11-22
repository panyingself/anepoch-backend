package com.keeay.anepoch.backend.biz.securityloginsetting;

import com.keeay.anepoch.backend.biz.securityloginsetting.bo.SecurityLoginSettingBo;

/**
 * @author pany
 */
public interface SecurityLoginSettingBiz {
    /**
     * 查询登录安全设置，无记录时写入默认值
     *
     * @return 登录安全设置
     */
    SecurityLoginSettingBo fetchSetting();

    /**
     * 保存登录安全设置（单行更新）
     *
     * @param settingBo settingBo
     * @return success true orElse false
     */
    boolean saveSetting(SecurityLoginSettingBo settingBo);
}
