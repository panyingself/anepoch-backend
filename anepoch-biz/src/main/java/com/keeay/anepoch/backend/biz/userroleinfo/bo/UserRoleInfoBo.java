package com.keeay.anepoch.backend.biz.userroleinfo.bo;

import com.keeay.anepoch.backend.biz.roleinfo.bo.RoleInfoBo;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;
import java.util.List;

/**
 * @author py
 * @date 2019/4
 */
@Data
public class UserRoleInfoBo implements Serializable {
    /**
     * 主键id
     */
    private Long id;
    /**
     * 用户编码
     */
    private String userCode;
    /**
     * 用户拥有的角色
     */
    private String roleCodeList;
    /**
     * 用户拥有的角色
     */
    private List<RoleInfoBo> roleInfoBoList;
    /**
     * 备注
     */
    private String remark;
    /**
     * 创建人
     */
    private String createUser;
    /**
     * 创建时间
     */
    private java.util.Date createTime;
    /**
     * 修改人
     */
    private String updateUser;
    /**
     * 修改时间
     */
    private java.util.Date updateTime;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
    }
}

