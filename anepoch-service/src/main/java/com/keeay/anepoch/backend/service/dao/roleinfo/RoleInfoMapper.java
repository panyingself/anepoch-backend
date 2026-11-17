package com.keeay.anepoch.backend.service.dao.roleinfo;

import com.keeay.anepoch.backend.commons.model.*;
import com.keeay.anepoch.backend.service.dao.BaseMapper;
import com.keeay.anepoch.backend.commons.model.query.RoleInfoQuery;
import com.keeay.anepoch.backend.commons.model.query.UserInfoQuery;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author py
 * @date 2019/4
 */
@Repository
public interface RoleInfoMapper extends BaseMapper<RoleInfo> {
    /**
     * 分页查询
     *
     * @param roleInfoQuery roleInfoQuery
     * @return data list
     */
    List<RoleInfo> pageList(RoleInfoQuery roleInfoQuery);

    /**
     * 根据codeList查询list
     *
     * @param codeList codeList
     * @return data list
     */
    List<RoleInfo> getListByCodeList(@Param("codeList") List<String> codeList);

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
    Integer deleteByRoleCodeList(@Param("roleCodeList") List<String> roleCodeList);
}
