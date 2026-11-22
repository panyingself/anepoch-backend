package com.keeay.anepoch.backend.biz.securityiprule;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.backend.biz.securityiprule.bo.SecurityIpRuleBo;

/**
 * @author pany
 */
public interface SecurityIpRuleBiz {
    /**
     * 新增 record
     *
     * @param addSecurityIpRuleBo addSecurityIpRuleBo
     * @return success true orElse false
     */
    boolean add(SecurityIpRuleBo addSecurityIpRuleBo);

    /**
     * 修改 record
     *
     * @param editSecurityIpRuleBo editSecurityIpRuleBo
     * @return success true orElse false
     */
    boolean editById(SecurityIpRuleBo editSecurityIpRuleBo);

    /**
     * 分页查询 record 集合
     *
     * @param querySecurityIpRuleBo querySecurityIpRuleBo
     * @return 分页结果
     */
    CommonPage<SecurityIpRuleBo> pageList(SecurityIpRuleBo querySecurityIpRuleBo);

    /**
     * 根据id删除数据
     *
     * @param id id
     * @return success true orElse false
     */
    Boolean removeById(Long id);
}
