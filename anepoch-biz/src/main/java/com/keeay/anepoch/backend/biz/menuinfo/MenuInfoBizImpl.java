
package com.keeay.anepoch.backend.biz.menuinfo;

import com.google.common.base.Strings;
import com.keeay.anepoch.base.commons.exception.BizException;
import com.keeay.anepoch.base.commons.lang.Safes;
import com.keeay.anepoch.base.commons.monitor.BaseBizTemplate;
import com.keeay.anepoch.base.commons.utils.ConditionUtils;
import com.keeay.anepoch.base.commons.utils.JoinerUtils;
import com.keeay.anepoch.base.commons.utils.JsonMoreUtils;
import com.keeay.anepoch.backend.biz.menuinfo.bo.*;
import com.keeay.anepoch.backend.biz.menupermissioninfo.MenuPermissionInfoBiz;
import com.keeay.anepoch.backend.biz.menupermissioninfo.bo.MenuPermissionInfoBo;
import com.keeay.anepoch.backend.biz.permissioninfo.PermissionInfoBiz;
import com.keeay.anepoch.backend.biz.rolemenuinfo.RoleMenuInfoBiz;
import com.keeay.anepoch.backend.biz.userroleinfo.UserRoleInfoBiz;
import com.keeay.anepoch.backend.commons.model.MenuInfo;
import com.keeay.anepoch.backend.service.service.menuinfo.MenuInfoService;
import com.keeay.anepoch.backend.biz.menuinfo.converter.MenuInfoBoConverter;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


/**
 * @author py
 * @date 2019/4
 */
@Service
@Slf4j
public class MenuInfoBizImpl implements MenuInfoBiz {
    private static final String MENU_TREE_HEAD_NODE_FLAG = "-1";
    @Resource
    private MenuInfoService menuInfoService;
    @Resource
    private RoleMenuInfoBiz roleMenuInfoBiz;
    @Resource
    private UserRoleInfoBiz userRoleInfoBiz;
    @Resource
    private MenuPermissionInfoBiz menuPermissionInfoBiz;

    /**
     * 新增 record
     *
     * @param addMenuInfoBo addMenuInfoBo
     * @return success true orElse false
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(MenuInfoBo addMenuInfoBo) {
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(addMenuInfoBo), "addMenuInfoBo is null");
            }

            @Override
            protected Boolean process() {
                //新增菜单信息
                MenuInfo newMenuInfo = MenuInfoBoConverter.convertToMenuInfo(addMenuInfoBo);
                if (!StringUtils.equalsIgnoreCase(newMenuInfo.getParentMenuCode(), MENU_TREE_HEAD_NODE_FLAG)
                        && !StringUtils.startsWith(newMenuInfo.getMenuCode(), newMenuInfo.getParentMenuCode())) {
                    newMenuInfo.setMenuCode(newMenuInfo.getParentMenuCode() + Strings.padStart(newMenuInfo.getMenuCode(), 2, '0'));
                }
                menuInfoService.insert(newMenuInfo);
                if (CollectionUtils.isNotEmpty(addMenuInfoBo.getPermissionList())) {
                    // 增加菜单权限关联信息
                    MenuPermissionInfoBo addMenuPermissionInfoBo = new MenuPermissionInfoBo();
                    addMenuPermissionInfoBo.setMenuCode(newMenuInfo.getMenuCode());
                    addMenuPermissionInfoBo.setPermissionCodeList(JoinerUtils.JOINER_COMMA.join(addMenuInfoBo.getPermissionList()));
                    menuPermissionInfoBiz.add(addMenuPermissionInfoBo);
                }
                return true;
            }
        }.execute();
    }

    /**
     * 修改 record
     *
     * @param editMenuInfoBo editMenuInfoBo
     * @return success true orElse false
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean editById(MenuInfoBo editMenuInfoBo) {
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(Objects.nonNull(editMenuInfoBo), "editMenuInfoBo is null");
                ConditionUtils.checkArgument(Objects.nonNull(editMenuInfoBo.getId()), "editMenuInfoBo id is null");
            }

            @Override
            protected Boolean process() {
                MenuInfo oldMenuInfo = menuInfoService.getDetailById(editMenuInfoBo.getId());
                ConditionUtils.checkArgument(Objects.nonNull(oldMenuInfo), "oldMenuInfo is null");
                //禁止修改menuCode
                if (!StringUtils.equalsIgnoreCase(editMenuInfoBo.getMenuCode(), oldMenuInfo.getMenuCode())) {
                    throw new BizException("禁止修改菜单编码");
                }
                //修改记录
                MenuInfo waitToUpdate = MenuInfoBoConverter.convertToMenuInfo(editMenuInfoBo);
                menuInfoService.update(waitToUpdate);
                //修改关联的permission记录
                updateMenuPermissionData(editMenuInfoBo);
                return true;
            }

            private void updateMenuPermissionData(MenuInfoBo editMenuInfoBo) {
                //未携带权限列表时保持原有菜单-权限关联不变
                if (CollectionUtils.isEmpty(editMenuInfoBo.getPermissionList())) {
                    return;
                }
                MenuPermissionInfoBo oldMenuPermissionData = menuPermissionInfoBiz.fetchDetailByCode(editMenuInfoBo.getMenuCode());
                if (Objects.isNull(oldMenuPermissionData)) {
                    log.info("新增 menuPermission 数据");
                    //新增
                    MenuPermissionInfoBo addData = new MenuPermissionInfoBo();
                    addData.setMenuCode(editMenuInfoBo.getMenuCode());
                    addData.setPermissionCodeList(JoinerUtils.JOINER_COMMA.join(editMenuInfoBo.getPermissionList()));
                    menuPermissionInfoBiz.add(addData);
                    return;
                }
                //修改
                log.info("修改 menuPermission 数据");
                MenuPermissionInfoBo editData = new MenuPermissionInfoBo();
                editData.setMenuCode(editMenuInfoBo.getMenuCode());
                editData.setPermissionCodeList(JoinerUtils.JOINER_COMMA.join(editMenuInfoBo.getPermissionList()));
                menuPermissionInfoBiz.editByMenuCode(editData);
            }
        }.execute();
    }

    /**
     * 通过菜单编码删除菜单
     *
     * @param menuCode menuCode
     * @return success true orElse false
     */
    @Override
    public boolean removeByCode(String menuCode) {
        log.info("deleteByCode biz start, menuCode : {}", menuCode);
        return new BaseBizTemplate<Boolean>() {
            @Override
            protected Boolean process() {
                //查询是否还有子菜单
                MenuInfo query = new MenuInfo();
                query.setParentMenuCode(menuCode);
                List<MenuInfo> childrenList = menuInfoService.list(query);
                ConditionUtils.checkArgument(CollectionUtils.isEmpty(childrenList), "还有子菜单.不允许删除");
                // 删除菜单
                menuInfoService.deleteByMenuCode(menuCode);
                // 删除菜单-权限关联信息
                menuPermissionInfoBiz.removeByMenuCodeList(Lists.newArrayList(menuCode));
                return true;
            }
        }.execute();
    }

    /**
     * 通过菜单编码查询菜单
     *
     * @param menuCode menuCode
     * @return success true orElse false
     */
    @Override
    public MenuInfoBo fetchDetailByCode(String menuCode) {
        log.info("fetchDetailByCode biz start, menuCode : {}", menuCode);
        return new BaseBizTemplate<MenuInfoBo>() {
            @Override
            protected void checkParam() {
                ConditionUtils.checkArgument(StringUtils.isNotBlank(menuCode), "menuCode is blank");
            }

            @Override
            protected MenuInfoBo process() {
                //查询菜单数据
                List<MenuInfo> menuInfoList = menuInfoService.listByMenuCodes(Lists.newArrayList(menuCode));
                if (CollectionUtils.isEmpty(menuInfoList)) {
                    log.warn("fetchDetailByCode biz fast end, menuInfoList is empty");
                    return null;
                }
                MenuInfoBo menuInfoBo = JsonMoreUtils.toBean(JsonMoreUtils.toJson(menuInfoList.get(0)), MenuInfoBo.class);
                //查询权限数据
                List<String> permissionCodeList = menuPermissionInfoBiz.fetchPermissionCodeList(Lists.newArrayList(menuCode));
                menuInfoBo.setPermissionList(Safes.of(permissionCodeList));
                return menuInfoBo;
            }
        }.execute();
    }

    /**
     * 查询record集合
     *
     * @return record list
     */
    @Override
    public List<MenuInfoBo> fetchTreeList() {
        return new BaseBizTemplate<List<MenuInfoBo>>() {
            @Override
            protected List<MenuInfoBo> process() {
                //todo 内存分页，一次性查询
                //可优化点: 缓存
                List<MenuInfo> fromDbList = menuInfoService.list(new MenuInfo());
                if (CollectionUtils.isEmpty(fromDbList)) {
                    return Lists.newArrayList();
                }
                //树化返回
                List<MenuInfo> sortedList = fromDbList.stream().sorted(Comparator.comparing(MenuInfo::getSort, Comparator.nullsLast(Comparator.naturalOrder()))).collect(Collectors.toList());
                return getTreeList(sortedList);
            }
        }.execute();
    }

    /**
     * 查询record集合
     *
     * @return record list
     */
    @Override
    public List<MenuInfoBo> fetchUserTreeList(String userCode) {
        log.info("getUserTreeList biz start, userCode : {}", userCode);
        return new BaseBizTemplate<List<MenuInfoBo>>() {
            @Override
            protected List<MenuInfoBo> process() {
                List<MenuInfo> menuListFromDb = getUserMenuList(userCode);
                //树化返回
                return getTreeList(menuListFromDb);
            }
        }.execute();
    }

    /**
     * 获取用户拥有哪些权限code
     *
     * @param userCode userCode
     * @return user menu code list
     */
    @Override
    public List<String> fetchUserHasMenuCodeList(String userCode) {
        log.info("getUserHasMenuCodeList biz start, userCode : {}", userCode);
        return new BaseBizTemplate<List<String>>() {
            @Override
            protected List<String> process() {
                List<MenuInfo> menuListFromDb = getUserMenuList(userCode);
                return menuListFromDb.stream()
                        .map(MenuInfo::getMenuCode)
                        .collect(Collectors.toList());
            }
        }.execute();
    }

    private List<MenuInfo> getUserMenuList(String userCode) {
        //根据用户编码查询拥有的菜单信息
        List<String> roleCodeList = userRoleInfoBiz.getRoleListByUserCode(userCode);
        ConditionUtils.checkArgument(CollectionUtils.isNotEmpty(roleCodeList), "用户没有角色权限信息");
        //如果是超管{===强制查询所有菜单===}
        if (roleCodeList.contains("1001")) {
            List<MenuInfo> menuListFromDb = menuInfoService.list(new MenuInfo());
            ConditionUtils.checkArgument(CollectionUtils.isNotEmpty(menuListFromDb), "超管权限未初始化");
            return menuListFromDb;
        }
        //获取菜单所拥有的权限菜单信息
        List<String> hasMenuCodeList = roleMenuInfoBiz.getMenuCodeListByRoleCodes(roleCodeList);
        ConditionUtils.checkArgument(CollectionUtils.isNotEmpty(hasMenuCodeList), "用户没有拥有菜单权限信息");
        //全量菜单用于补全祖先节点（授权可能只存储了叶子菜单）
        List<MenuInfo> allMenuList = menuInfoService.list(new MenuInfo());
        Map<String, MenuInfo> allMenuMap = allMenuList.stream()
                .collect(Collectors.toMap(MenuInfo::getMenuCode, data -> data, (k, v) -> k));
        LinkedHashSet<String> menuCodeSet = new LinkedHashSet<>();
        for (String menuCode : hasMenuCodeList) {
            String currentCode = menuCode;
            //向上追溯祖先链
            while (StringUtils.isNotBlank(currentCode) && !MENU_TREE_HEAD_NODE_FLAG.equals(currentCode)) {
                if (!menuCodeSet.add(currentCode)) {
                    break;
                }
                MenuInfo currentMenu = allMenuMap.get(currentCode);
                currentCode = Objects.isNull(currentMenu) ? null : currentMenu.getParentMenuCode();
            }
        }
        //查询拥有的菜单信息
        List<MenuInfo> menuListFromDb = menuCodeSet.stream()
                .map(allMenuMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        ConditionUtils.checkArgument(CollectionUtils.isNotEmpty(menuListFromDb), "用户没有拥有菜单列表权限");
        return menuListFromDb;
    }

    private List<MenuInfoBo> getTreeList(List<MenuInfo> targetList) {
        //分组
        Map<String, List<MenuInfoBo>> parentGroupMap = targetList.stream()
                .map(data -> JsonMoreUtils.toBean(JsonMoreUtils.toJson(data), MenuInfoBo.class))
                .collect(Collectors.groupingBy(MenuInfoBo::getParentMenuCode));
        //获取头/根结点
        List<MenuInfoBo> rootNodeList = parentGroupMap.get(MENU_TREE_HEAD_NODE_FLAG);
        if (CollectionUtils.isEmpty(rootNodeList)) {
            return Lists.newArrayListWithCapacity(0);
        }
        //递归fill菜单数据
        fillChildren(rootNodeList, parentGroupMap);
        return rootNodeList;
    }

    public void fillChildren(List<MenuInfoBo> currentMenuList, Map<String, List<MenuInfoBo>> parentGroupMap) {
        //寻找children
        for (MenuInfoBo currentMenu : currentMenuList) {
            List<MenuInfoBo> children = parentGroupMap.get(currentMenu.getMenuCode());
            if (CollectionUtils.isEmpty(children)) {
                continue;
            }
            currentMenu.setChildren(children);
            //fill children
            this.fillChildren(children, parentGroupMap);
        }
    }


}

