
package com.keeay.anepoch.backend.biz.userinfo;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.backend.biz.userinfo.bo.*;

import java.util.List;


/**
 * @author py
 * @date 2019/4
 */
public interface UserInfoBiz {
    /**
     * 新增 record
     *
     * @param addUserInfoBo addUserInfoBo
     * @return success true orElse false
     */
    Boolean add(UserInfoBo addUserInfoBo);

    /**
     * 修改 record
     *
     * @param editUserInfoBo editUserInfoBo
     * @return success true orElse false
     */
    Boolean editById(UserInfoBo editUserInfoBo);

    /**
     * 修改 record active状态
     *
     * @param editUserInfoBo editUserInfoBo
     * @return success true orElse false
     */
    Boolean changeEnable(UserInfoBo editUserInfoBo);

    /**
     * 修改 record active状态
     *
     * @param editUserInfoBo editUserInfoBo
     * @return success true orElse false
     */
    Boolean resetPassword(UserInfoBo editUserInfoBo);

    /**
     * 新增 record
     *
     * @param userCode userCode
     * @return success true orElse false
     */
    Boolean removeByUserCode(String userCode);

    /**
     * 查询record集合
     *
     * @param queryUserInfoBo queryUserInfoBo
     * @return record list
     */
    List<UserInfoBo> list(UserInfoBo queryUserInfoBo);

    /**
     * 查询record detail
     *
     * @param recordId recordId
     * @return record detail
     */
    UserInfoBo fetchDetailById(Long recordId);

    /**
     * 分页查询列表
     *
     * @param pageQueryBo pageQueryBo
     * @return page list
     */
    CommonPage<UserInfoBo> pageList(UserInfoBo pageQueryBo);

}

