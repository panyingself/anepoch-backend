package com.keeay.anepoch.backend.service.service.securityiprule;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.backend.service.dao.securityiprule.SecurityIpRuleMapper;
import com.keeay.anepoch.backend.commons.model.query.SecurityIpRuleQuery;
import org.springframework.stereotype.Service;
import com.keeay.anepoch.backend.service.service.BaseServiceImpl;
import com.keeay.anepoch.backend.commons.model.*;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author pany
 */
@Service
public class SecurityIpRuleServiceImpl extends BaseServiceImpl<SecurityIpRule, Long> implements SecurityIpRuleService {
    @Resource
    private SecurityIpRuleMapper securityIpRuleMapper;

    /**
     * securityIpRuleQuery
     *
     * @param securityIpRuleQuery securityIpRuleQuery
     * @param pageNum             页码
     * @param pageSize            每页显示的条数
     * @return IP 规则列表
     */
    @Override
    public CommonPage<SecurityIpRule> pageList(SecurityIpRuleQuery securityIpRuleQuery, Integer pageNum, Integer pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<SecurityIpRule> list = this.securityIpRuleMapper.pageList(securityIpRuleQuery);
        PageInfo<SecurityIpRule> pageInfo = new PageInfo<>(list);
        return new CommonPage<>((long) pageInfo.getPageNum(), (long) pageInfo.getPageSize(), pageInfo.getTotal(), pageInfo.getList());
    }

    /**
     * 通过id删除数据
     *
     * @param id id
     * @return success true orElse false
     */
    @Override
    public Boolean deleteById(Long id) {
        if (Objects.isNull(id)) {
            return false;
        }
        return this.securityIpRuleMapper.deleteById(id) > 0;
    }
}
