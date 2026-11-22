package com.keeay.anepoch.backend.biz.securityiprule.converter;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.biz.securityiprule.bo.*;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import java.util.Objects;
import lombok.Data;
/**
 * @author pany
 */
@Data
public class SecurityIpRuleBoConverter {
	public static SecurityIpRule convertToSecurityIpRule(SecurityIpRuleBo targetBo) {
		if (Objects.isNull(targetBo)) {
			return null;
		}
		return JsonMoreUtils.toBean(JsonMoreUtils.toJson(targetBo),SecurityIpRule.class);
	}
}
