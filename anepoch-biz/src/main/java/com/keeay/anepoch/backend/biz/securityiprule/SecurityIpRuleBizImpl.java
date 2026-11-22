package com.keeay.anepoch.backend.biz.securityiprule;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.base.commons.monitor.BaseBizTemplate;
import com.keeay.anepoch.base.commons.utils.ConditionUtils;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import com.keeay.anepoch.backend.biz.securityiprule.bo.SecurityIpRuleBo;
import com.keeay.anepoch.backend.biz.securityiprule.converter.SecurityIpRuleBoConverter;
import com.keeay.anepoch.backend.commons.model.SecurityIpRule;
import com.keeay.anepoch.backend.commons.model.query.SecurityIpRuleQuery;
import com.keeay.anepoch.backend.service.service.securityiprule.SecurityIpRuleService;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * @author pany
 */
@Service
@Slf4j
public class SecurityIpRuleBizImpl implements SecurityIpRuleBiz {
    @Resource
    private SecurityIpRuleService securityIpRuleService;

    /**
     * 新增 record
     *
     * @param addSecurityIpRuleBo addSecurityIpRuleBo
     * @return success true orElse false
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(SecurityIpRuleBo addSecurityIpRuleBo) {
        log.info("add biz start, addSecurityIpRuleBo : {}", addSecurityIpRuleBo);
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(addSecurityIpRuleBo), "addSecurityIpRuleBo is null");
            }

            @Override
            protected Boolean process() {
                SecurityIpRule newSecurityIpRule = SecurityIpRuleBoConverter.convertToSecurityIpRule(addSecurityIpRuleBo);
                securityIpRuleService.insert(newSecurityIpRule);
                return true;
            }
        }.execute();
    }

    /**
     * 修改 record
     *
     * @param editSecurityIpRuleBo editSecurityIpRuleBo
     * @return success true orElse false
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editById(SecurityIpRuleBo editSecurityIpRuleBo) {
        log.info("editById biz start, editSecurityIpRuleBo : {}", editSecurityIpRuleBo);
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(editSecurityIpRuleBo), "editSecurityIpRuleBo is null");
                ConditionUtils.checkArgument(Objects.nonNull(editSecurityIpRuleBo.getId()), "editSecurityIpRuleBo id is null");
            }

            @Override
            protected Boolean process() {
                SecurityIpRule oldSecurityIpRule = securityIpRuleService.getDetailById(editSecurityIpRuleBo.getId());
                ConditionUtils.checkArgument(Objects.nonNull(oldSecurityIpRule), "oldSecurityIpRule is null");
                //修改记录
                SecurityIpRule waitToUpdate = SecurityIpRuleBoConverter.convertToSecurityIpRule(editSecurityIpRuleBo);
                securityIpRuleService.update(waitToUpdate);
                return true;
            }
        }.execute();
    }

    /**
     * 分页查询 record 集合
     *
     * @param querySecurityIpRuleBo querySecurityIpRuleBo
     * @return 分页结果
     */
    @Override
    public CommonPage<SecurityIpRuleBo> pageList(SecurityIpRuleBo querySecurityIpRuleBo) {
        return new BaseBizTemplate<CommonPage<SecurityIpRuleBo>>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(querySecurityIpRuleBo), "querySecurityIpRuleBo is null");
            }

            @Override
            protected CommonPage<SecurityIpRuleBo> process() {
                SecurityIpRuleQuery securityIpRuleQuery =
                        JsonMoreUtils.toBean(JsonMoreUtils.toJson(querySecurityIpRuleBo), SecurityIpRuleQuery.class);
                CommonPage<SecurityIpRule> pageResult = securityIpRuleService.pageList(securityIpRuleQuery,
                        querySecurityIpRuleBo.getCurrentPage().intValue(), querySecurityIpRuleBo.getPageSize().intValue());
                List<SecurityIpRule> dataList = pageResult.getDataList();
                if (CollectionUtils.isEmpty(dataList)) {
                    return new CommonPage<>(pageResult.getCurrentPage(), pageResult.getPageSize(),
                            pageResult.getTotalCount(), Lists.newArrayList());
                }
                List<SecurityIpRuleBo> list = JsonMoreUtils.ofList(JsonMoreUtils.toJson(dataList), SecurityIpRuleBo.class);
                return new CommonPage<>(pageResult.getCurrentPage(), pageResult.getPageSize(), pageResult.getTotalCount(), list);
            }
        }.execute();
    }

    /**
     * 根据id删除数据
     *
     * @param id id
     * @return success true orElse false
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean removeById(Long id) {
        log.info("removeById biz start, id : {}", id);
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(id), "id is null");
            }

            @Override
            protected Boolean process() {
                SecurityIpRule oldSecurityIpRule = securityIpRuleService.getDetailById(id);
                ConditionUtils.checkArgument(Objects.nonNull(oldSecurityIpRule), "oldSecurityIpRule is null");
                //按id物理删除
                return securityIpRuleService.deleteById(id);
            }
        }.execute();
    }
}
