package com.keeay.anepoch.backend.biz.securityloginsetting.converter;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.biz.securityloginsetting.bo.*;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import java.util.Objects;
import lombok.Data;
/**
 * @author pany
 */
@Data
public class SecurityLoginSettingBoConverter {
	public static SecurityLoginSetting convertToSecurityLoginSetting(SecurityLoginSettingBo targetBo) {
		if (Objects.isNull(targetBo)) {
			return null;
		}
		return JsonMoreUtils.toBean(JsonMoreUtils.toJson(targetBo),SecurityLoginSetting.class);
	}
}
