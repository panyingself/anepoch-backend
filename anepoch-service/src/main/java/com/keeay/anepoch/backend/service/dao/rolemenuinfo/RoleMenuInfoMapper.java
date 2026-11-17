package com.keeay.anepoch.backend.service.dao.rolemenuinfo;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.service.dao.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author py
 * @date 2019/4
 */
@Repository
public interface RoleMenuInfoMapper extends BaseMapper<RoleMenuInfo> {
    /**
     * 通过角色codes获取角色拥有的菜单信息
     *
     * @param roleCodes roleCodes
     * @return 角色菜单信息
     */
    List<RoleMenuInfo> getRoleMenuListByRoleCodes(@Param("roleCodes") List<String> roleCodes);

    /**
     * 通过roleCode修改数据
     *
     * @param roleMenuInfo roleMenuInfo
     * @return success true orElse false
     */
    Boolean updateByRoleCode(RoleMenuInfo roleMenuInfo);

    /**
     * 根据role code获取数据
     *
     * @param roleCode roleCode
     * @return record
     */
    RoleMenuInfo getOneByRoleCode(@Param("roleCode") String roleCode);

    /**
     * 通过roleCodeList 删除数据
     *
     * @param roleCodeList roleCodeList
     * @return success true orElse false
     */
    Integer deleteByRoleCodeList(@Param("roleCodeList") List<String> roleCodeList);
}
