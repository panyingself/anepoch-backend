package com.keeay.anepoch.backend.service.service.securityiprule;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.commons.model.query.SecurityIpRuleQuery;
import com.keeay.anepoch.backend.service.service.BaseService;

/**
 * @author pany
 */
public interface SecurityIpRuleService extends BaseService<SecurityIpRule, Long> {

    /**
     * securityIpRuleQuery
     *
     * @param securityIpRuleQuery securityIpRuleQuery
     * @param pageNum             页码
     * @param pageSize            每页显示的条数
     * @return IP 规则列表
     */
    CommonPage<SecurityIpRule> pageList(SecurityIpRuleQuery securityIpRuleQuery, Integer pageNum, Integer pageSize);

    /**
     * 通过id删除数据
     *
     * @param id id
     * @return success true orElse false
     */
    Boolean deleteById(Long id);
}
