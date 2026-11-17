package com.keeay.anepoch.backend.biz.organizationinfo.converter;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.biz.organizationinfo.bo.*;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import java.util.Objects;
import lombok.Data;
/**
 * @author AI Admin
 */
@Data
public class OrganizationInfoBoConverter {
	public static OrganizationInfo convertToOrganizationInfo(OrganizationInfoBo targetBo) {
		if (Objects.isNull(targetBo)) {
			return null;
		}
		return JsonMoreUtils.toBean(JsonMoreUtils.toJson(targetBo),OrganizationInfo.class);
		//或者构建你的实际逻辑
//		return OrganizationInfo.builder()
////				//fit your code
////				.build();
	}
}


