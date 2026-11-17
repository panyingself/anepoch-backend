package com.keeay.anepoch.backend.commons.model.query;

import com.keeay.anepoch.backend.commons.model.UserInfo;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

/**
 * Description:
 *
 * @author -  pany
 * Time - 2024/7/18 - 17:15
 */
@Data
public class UserInfoQuery extends UserInfo {
    private String organizationCodeLike;
    private String userNameKeyword;
    private String phoneKeyword;
    /**
     * 通用关键字：匹配登录名 / 用户名 / 邮箱
     */
    private String keyword;
    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
    }
}
