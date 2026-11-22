package com.keeay.anepoch.backend.service.dao.securityiprule;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.service.dao.BaseMapper;
import com.keeay.anepoch.backend.commons.model.query.SecurityIpRuleQuery;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author pany
 */
@Repository
public interface SecurityIpRuleMapper extends BaseMapper<SecurityIpRule> {
    /**
     * 分页查询
     *
     * @param securityIpRuleQuery securityIpRuleQuery
     * @return data list
     */
    List<SecurityIpRule> pageList(SecurityIpRuleQuery securityIpRuleQuery);

    /**
     * 根据id删除数据
     *
     * @param id id
     * @return delete count
     */
    Integer deleteById(@Param("id") Long id);
}
