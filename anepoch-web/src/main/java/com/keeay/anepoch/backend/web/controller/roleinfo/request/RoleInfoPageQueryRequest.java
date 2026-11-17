package com.keeay.anepoch.backend.web.controller.roleinfo.request;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * @author py
 * @date 2019/4
 */
@Data
public class RoleInfoPageQueryRequest extends CommonPage {
    private Long id;

    private String roleCode;

    private String roleName;

    private String remark;

    private String createUser;

    private java.util.Date createTime;

    private String updateUser;

    private java.util.Date updateTime;

    /**
     * 角色名称关键字
     */
    private String roleNameKeyword;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
    }
}
