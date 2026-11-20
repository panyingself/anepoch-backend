package com.keeay.anepoch.backend.web.controller.admin.role;

import com.keeay.anepoch.base.commons.exception.BizException;
import com.keeay.anepoch.backend.biz.menuinfo.MenuInfoBiz;
import com.keeay.anepoch.backend.biz.menuinfo.bo.MenuInfoBo;
import com.keeay.anepoch.backend.biz.roleinfo.RoleInfoBiz;
import com.keeay.anepoch.backend.biz.roleinfo.bo.RoleInfoBo;
import com.keeay.anepoch.backend.biz.rolemenuinfo.RoleMenuInfoBiz;
import com.keeay.anepoch.backend.biz.rolemenuinfo.bo.RoleMenuInfoBo;
import com.keeay.anepoch.backend.web.controller.admin.common.WebDateUtils;
import com.keeay.anepoch.backend.web.controller.admin.role.request.RoleSaveRequest;
import com.keeay.anepoch.backend.web.controller.admin.role.response.RoleItemResponse;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统管理-角色接口，路径与字段对齐 anepoch-fe /api/admin/role
 *
 * @author pany
 */
@RestController
@RequestMapping("api/admin/roles")
public class RoleAdminController {

    /**
     * role_menu 全选标记后缀：menuCode 以 * 结尾表示该菜单整棵子树授权
     */
    private static final String MENU_FULL_CHECK_FLAG = "*";

    @Resource
    private RoleInfoBiz roleInfoBiz;
    @Resource
    private RoleMenuInfoBiz roleMenuInfoBiz;
    @Resource
    private MenuInfoBiz menuInfoBiz;

    /**
     * 查询全部角色
     */
    @GetMapping("list")
    public List<RoleItemResponse> list() {
        return roleInfoBiz.list(new RoleInfoBo()).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * 新增角色
     */
    @PostMapping("add")
    public void add(@RequestBody RoleSaveRequest request) {
        roleInfoBiz.add(buildSaveBo(request, false));
    }

    /**
     * 编辑角色
     */
    @PutMapping("editById")
    public void editById(@RequestBody RoleSaveRequest request) {
        if (Objects.isNull(request.getId())) {
            throw new BizException("角色id不能为空");
        }
        roleInfoBiz.editById(buildSaveBo(request, true));
    }

    /**
     * 删除角色
     */
    @DeleteMapping("remove")
    public void remove(@RequestParam Long id) {
        RoleInfoBo roleInfoBo = requireRole(id);
        roleInfoBiz.removeByCode(roleInfoBo.getRoleCode());
    }

    /**
     * 查询角色已分配的资源 id 集合
     */
    @GetMapping("{id}/resource-ids")
    public List<Long> fetchRoleResourceIds(@PathVariable Long id) {
        RoleInfoBo roleInfoBo = requireRole(id);
        List<RoleMenuInfoBo> roleMenuInfoBoList =
                roleMenuInfoBiz.getRoleMenuListByRoleCodes(Collections.singletonList(roleInfoBo.getRoleCode()));
        if (CollectionUtils.isEmpty(roleMenuInfoBoList)) {
            return Collections.emptyList();
        }
        //全量菜单 code -> 菜单，用于 code 转 id 以及全选标记展开
        Map<String, MenuInfoBo> menuMap = loadAllMenuMap();
        LinkedHashSet<Long> resourceIds = new LinkedHashSet<>();
        for (RoleMenuInfoBo roleMenuInfoBo : roleMenuInfoBoList) {
            for (String menuCode : roleMenuInfoBo.getMenuCodeList()) {
                if (StringUtils.endsWith(menuCode, MENU_FULL_CHECK_FLAG)) {
                    String prefix = StringUtils.removeEnd(menuCode, MENU_FULL_CHECK_FLAG);
                    menuMap.values().stream()
                            .filter(menu -> StringUtils.equals(menu.getMenuCode(), prefix)
                                    || StringUtils.startsWith(menu.getMenuCode(), prefix))
                            .map(MenuInfoBo::getId)
                            .forEach(resourceIds::add);
                } else {
                    MenuInfoBo menuInfoBo = menuMap.get(menuCode);
                    if (Objects.nonNull(menuInfoBo)) {
                        resourceIds.add(menuInfoBo.getId());
                    }
                }
            }
        }
        return new ArrayList<>(resourceIds);
    }

    /**
     * 为角色分配资源（前端树勾选的全量 id，原样存储）
     */
    @PutMapping("{id}/resources")
    public void assignResources(@PathVariable Long id, @RequestBody List<Long> resourceIds) {
        RoleInfoBo roleInfoBo = requireRole(id);
        //清空且尚无授权记录时直接返回
        if (CollectionUtils.isEmpty(resourceIds)) {
            RoleMenuInfoBo queryBo = new RoleMenuInfoBo();
            queryBo.setRoleCode(roleInfoBo.getRoleCode());
            if (CollectionUtils.isEmpty(roleMenuInfoBiz.list(queryBo))) {
                return;
            }
        }
        Map<Long, MenuInfoBo> menuIdMap = loadAllMenuMap().values().stream()
                .collect(Collectors.toMap(MenuInfoBo::getId, Function.identity(), (k, v) -> k));
        List<String> menuCodeList = new ArrayList<>();
        for (Long resourceId : resourceIds) {
            MenuInfoBo menuInfoBo = menuIdMap.get(resourceId);
            if (Objects.isNull(menuInfoBo)) {
                throw new BizException("所选资源不存在");
            }
            menuCodeList.add(menuInfoBo.getMenuCode());
        }
        RoleMenuInfoBo roleMenuInfoBo = new RoleMenuInfoBo();
        roleMenuInfoBo.setRoleCode(roleInfoBo.getRoleCode());
        roleMenuInfoBo.setMenuCodeList(menuCodeList);
        roleMenuInfoBiz.editByRoleCode(roleMenuInfoBo);
    }

    private RoleInfoBo requireRole(Long id) {
        RoleInfoBo queryBo = new RoleInfoBo();
        queryBo.setId(id);
        List<RoleInfoBo> roleInfoBoList = roleInfoBiz.list(queryBo);
        if (CollectionUtils.isEmpty(roleInfoBoList)) {
            throw new BizException("角色不存在");
        }
        return roleInfoBoList.get(0);
    }

    private Map<String, MenuInfoBo> loadAllMenuMap() {
        List<MenuInfoBo> flatList = new ArrayList<>();
        flattenMenus(menuInfoBiz.fetchTreeList(), flatList);
        return flatList.stream()
                .collect(Collectors.toMap(MenuInfoBo::getMenuCode, Function.identity(), (k, v) -> k));
    }

    private void flattenMenus(List<MenuInfoBo> treeList, List<MenuInfoBo> flatList) {
        if (CollectionUtils.isEmpty(treeList)) {
            return;
        }
        for (MenuInfoBo node : treeList) {
            flatList.add(node);
            flattenMenus(node.getChildren(), flatList);
        }
    }

    private RoleInfoBo buildSaveBo(RoleSaveRequest request, boolean edit) {
        RoleInfoBo bo = new RoleInfoBo();
        bo.setId(request.getId());
        bo.setRoleCode(StringUtils.trim(request.getCode()));
        bo.setRoleName(StringUtils.trim(request.getName()));
        bo.setRemark(request.getDescription());
        if (Objects.nonNull(request.getStatus())) {
            bo.setActiveStatus(request.getStatus());
        }
        if (!edit) {
            bo.setCreateTime(new java.util.Date());
            bo.setCreateUser(com.keeay.anepoch.backend.commons.context.UserContext.getUser().getUserName());
        }
        return bo;
    }

    private RoleItemResponse toResponse(RoleInfoBo bo) {
        RoleItemResponse response = new RoleItemResponse();
        response.setId(bo.getId());
        response.setName(bo.getRoleName());
        response.setCode(bo.getRoleCode());
        response.setDescription(bo.getRemark());
        response.setStatus(Objects.isNull(bo.getActiveStatus()) ? 0 : bo.getActiveStatus());
        response.setCreatedAt(WebDateUtils.format(bo.getCreateTime()));
        return response;
    }
}
