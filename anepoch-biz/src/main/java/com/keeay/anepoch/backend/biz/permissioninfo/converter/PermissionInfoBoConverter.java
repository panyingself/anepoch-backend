package com.keeay.anepoch.backend.biz.permissioninfo.converter;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.biz.permissioninfo.bo.*;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import java.util.Objects;
import lombok.Data;
/**
 * @author py
 * @date 2019/4
 */
@Data
public class PermissionInfoBoConverter {
	public static PermissionInfo convertToPermissionInfo(PermissionInfoBo targetBo) {
		if (Objects.isNull(targetBo)) {
			return null;
		}
		return JsonMoreUtils.toBean(JsonMoreUtils.toJson(targetBo),PermissionInfo.class);
		//或者构建你的实际逻辑
//		return PermissionInfo.builder()
////				//fit your code
////				.build();
	}
}


