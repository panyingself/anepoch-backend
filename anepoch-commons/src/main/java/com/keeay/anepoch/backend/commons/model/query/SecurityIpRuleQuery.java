package com.keeay.anepoch.backend.commons.model.query;

import com.keeay.anepoch.backend.commons.model.SecurityIpRule;
import lombok.Data;
import org.apache.commons.lang3.builder.ToStringBuilder;
import org.apache.commons.lang3.builder.ToStringStyle;

import java.io.Serializable;

/**
 * Description: IP 访问规则查询条件
 *
 * @author -  pany
 * Time - 2026/11/22 - 10:00
 */
@Data
public class SecurityIpRuleQuery extends SecurityIpRule implements Serializable {
    /**
     * 关键字：匹配 ip_value / remark
     */
    private String keyword;

    @Override
    public String toString() {
        return ToStringBuilder.reflectionToString(this, ToStringStyle.JSON_STYLE);
    }
}
