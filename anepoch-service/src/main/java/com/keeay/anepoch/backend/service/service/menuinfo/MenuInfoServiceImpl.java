package com.keeay.anepoch.backend.service.service.menuinfo;

import com.google.common.collect.Lists;
import com.keeay.anepoch.backend.service.dao.menuinfo.MenuInfoMapper;
import com.keeay.anepoch.backend.commons.model.MenuInfo;
import com.keeay.anepoch.backend.service.service.BaseServiceImpl;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * @author pany
 */
@Service
public class MenuInfoServiceImpl extends BaseServiceImpl<MenuInfo, Long> implements MenuInfoService {
    @Resource
    private MenuInfoMapper menuInfoMapper;

    /**
     * 通过menuCodes查询菜单信息
     *
     * @param menuCodes menuCodes menuCodes
     * @return 菜单信息
     */
    @Override
    public List<MenuInfo> listByMenuCodes(List<String> menuCodes) {
        if(CollectionUtils.isEmpty(menuCodes)){
            return Lists.newArrayListWithCapacity(0);
        }
        return menuInfoMapper.getMenuListByMenuCodes(menuCodes);
    }

    /**
     * 通过menuCode删除数据
     *
     * @param menuCode menuCode
     * @return success true orElse false
     */
    @Override
    public Boolean deleteByMenuCode(String menuCode) {
        if(StringUtils.isBlank(menuCode)){
            return false;
        }
        return menuInfoMapper.deleteByMenuCode(menuCode) > 0;
    }


}
