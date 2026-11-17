package com.keeay.anepoch.backend.service.service.roleinfo;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.commons.model.query.RoleInfoQuery;
import com.keeay.anepoch.backend.service.service.BaseService;

import java.util.List;

/**
 * @author pany
 */
public interface RoleInfoService extends BaseService<RoleInfo, Long> {

    /**
     * roleInfoQuery
     *
     * @param roleInfoQuery roleInfoQuery
     * @param pageNum       页码
     * @param pageSize      每页显示的条数
     * @return 用户列表
     */
    CommonPage<RoleInfo> pageList(RoleInfoQuery roleInfoQuery, Integer pageNum, Integer pageSize);

    /**
     * 根据codeList查询list
     *
     * @param codeList codeList
     * @return data list
     */
    List<RoleInfo> getListByCodeList(List<String> codeList);

    /**
     * 通过角色code修改数据
     *
     * @param roleInfo roleInfo
     * @return success true orElse false
     */
    Boolean updateByCode(RoleInfo roleInfo);

    /**
     * 通过roleCode 删除数据
     *
     * @param roleCodeList roleCodeList
     * @return success true orElse false
     */
    Boolean deleteByRoleCodeList(List<String> roleCodeList);
}
