package com.keeay.anepoch.backend.web.controller.admin.resource;

import com.keeay.anepoch.base.commons.exception.BizException;
import com.keeay.anepoch.backend.biz.menuinfo.MenuInfoBiz;
import com.keeay.anepoch.backend.biz.menuinfo.bo.MenuInfoBo;
import com.keeay.anepoch.backend.web.controller.admin.common.WebDateUtils;
import com.keeay.anepoch.backend.web.controller.admin.resource.request.ResourceSaveRequest;
import com.keeay.anepoch.backend.web.controller.admin.resource.response.ResourceNodeResponse;
import com.keeay.anepoch.backend.web.security.ApiPermissionRegistry;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 系统管理-资源（菜单）接口，路径与字段对齐 anepoch-fe /api/admin/resource
 * <p>
 * 资源类型映射 menu_info.type：0 目录(catalog) / 1 菜单(menu) / 2 按钮(button) / 3 接口(api)
 *
 * @author pany
 */
@RestController
@RequestMapping("api/admin/resources")
public class ResourceAdminController {

    /**
     * 资源树根节点父编码
     */
    private static final String ROOT_PARENT_CODE = "-1";

    /**
     * 允许挂载子资源的类型：目录、菜单
     */
    private static final Set<Integer> PARENT_ALLOWED_TYPES = new HashSet<Integer>() {{
        add(0);
        add(1);
    }};

    private static final Map<Integer, String> TYPE_NAME_MAP = new HashMap<Integer, String>() {{
        put(0, "catalog");
        put(1, "menu");
        put(2, "button");
        put(3, "api");
    }};

    private static final Map<String, Integer> TYPE_CODE_MAP = new HashMap<String, Integer>() {{
        put("catalog", 0);
        put("menu", 1);
        put("button", 2);
        put("api", 3);
    }};

    @Resource
    private MenuInfoBiz menuInfoBiz;
    @Resource
    private ApiPermissionRegistry apiPermissionRegistry;

    /**
     * 查询资源树
     */
    @GetMapping("tree")
    public List<ResourceNodeResponse> tree() {
        List<MenuInfoBo> treeList = menuInfoBiz.fetchTreeList();
        if (CollectionUtils.isEmpty(treeList)) {
            return Collections.emptyList();
        }
        Map<String, Long> codeIdMap = flatten(treeList).stream()
                .collect(java.util.stream.Collectors.toMap(MenuInfoBo::getMenuCode, MenuInfoBo::getId, (k, v) -> k));
        List<ResourceNodeResponse> result = new ArrayList<>();
        for (MenuInfoBo node : treeList) {
            result.add(toNodeResponse(node, codeIdMap));
        }
        return result;
    }

    /**
     * 新增资源
     */
    @PostMapping("add")
    public void add(@RequestBody ResourceSaveRequest request) {
        List<MenuInfoBo> flatList = flatten(menuInfoBiz.fetchTreeList());
        String parentMenuCode = resolveParentCode(request.getParentId(), flatList);
        validateParentType(request.getParentId(), flatList);
        MenuInfoBo bo = new MenuInfoBo();
        bo.setMenuCode(StringUtils.trim(request.getCode()));
        bo.setParentMenuCode(parentMenuCode);
        bo.setMenuName(StringUtils.trim(request.getName()));
        bo.setPath(request.getPath());
        Integer type = parseType(request.getType());
        bo.setType(type);
        bo.setHttpMethod(resolveHttpMethod(type, request.getHttpMethod()));
        bo.setSort(request.getSort());
        bo.setCreateTime(java.time.LocalDateTime.now());
        bo.setCreateUser(com.keeay.anepoch.backend.commons.context.UserContext.getUser().getUserName());
        menuInfoBiz.add(bo);
        apiPermissionRegistry.refresh();
    }

    /**
     * 编辑资源
     */
    @PutMapping("editById")
    public void editById(@RequestBody ResourceSaveRequest request) {
        if (Objects.isNull(request.getId())) {
            throw new BizException("资源id不能为空");
        }
        List<MenuInfoBo> flatList = flatten(menuInfoBiz.fetchTreeList());
        MenuInfoBo currentNode = flatList.stream()
                .filter(data -> Objects.equals(data.getId(), request.getId()))
                .findFirst()
                .orElseThrow(() -> new BizException("资源不存在"));
        String parentMenuCode = resolveParentCode(request.getParentId(), flatList);
        //防环：上级不能是自身
        if (StringUtils.equals(parentMenuCode, currentNode.getMenuCode())) {
            throw new BizException("上级资源不能是自身");
        }
        //防环：上级不能是自身子孙
        Set<String> descendantCodeSet = collectDescendantCodes(currentNode);
        if (descendantCodeSet.contains(parentMenuCode)) {
            throw new BizException("不能移动到自身的子资源下");
        }
        validateParentType(request.getParentId(), flatList);
        MenuInfoBo bo = new MenuInfoBo();
        bo.setId(request.getId());
        //菜单编码禁止修改，沿用库中原值
        bo.setMenuCode(currentNode.getMenuCode());
        bo.setParentMenuCode(parentMenuCode);
        bo.setMenuName(StringUtils.trim(request.getName()));
        bo.setPath(request.getPath());
        Integer type = parseType(request.getType());
        bo.setType(type);
        bo.setHttpMethod(resolveHttpMethod(type, request.getHttpMethod()));
        bo.setSort(request.getSort());
        menuInfoBiz.editById(bo);
        apiPermissionRegistry.refresh();
    }

    /**
     * 删除资源（存在子资源时不允许删除）
     */
    @DeleteMapping("remove")
    public void remove(@RequestParam Long id) {
        MenuInfoBo currentNode = flatten(menuInfoBiz.fetchTreeList()).stream()
                .filter(data -> Objects.equals(data.getId(), id))
                .findFirst()
                .orElseThrow(() -> new BizException("资源不存在"));
        menuInfoBiz.removeByCode(currentNode.getMenuCode());
        apiPermissionRegistry.refresh();
    }

    private String resolveParentCode(Long parentId, List<MenuInfoBo> flatList) {
        if (Objects.isNull(parentId)) {
            return ROOT_PARENT_CODE;
        }
        MenuInfoBo parentNode = flatList.stream()
                .filter(data -> Objects.equals(data.getId(), parentId))
                .findFirst()
                .orElseThrow(() -> new BizException("上级资源不存在"));
        return parentNode.getMenuCode();
    }

    /**
     * 按钮/接口层级下不允许再挂载资源
     */
    private void validateParentType(Long parentId, List<MenuInfoBo> flatList) {
        if (Objects.isNull(parentId)) {
            return;
        }
        MenuInfoBo parentNode = flatList.stream()
                .filter(data -> Objects.equals(data.getId(), parentId))
                .findFirst()
                .orElseThrow(() -> new BizException("上级资源不存在"));
        if (!PARENT_ALLOWED_TYPES.contains(parentNode.getType())) {
            throw new BizException("按钮/接口层级下不允许新增资源");
        }
    }

    private Integer parseType(String typeName) {
        Integer type = TYPE_CODE_MAP.get(StringUtils.lowerCase(StringUtils.trim(typeName)));
        if (Objects.isNull(type)) {
            throw new BizException("非法的资源类型");
        }
        return type;
    }

    /**
     * 仅按钮/接口资源维护 HTTP 方法；目录、菜单强制为空，避免误配。
     */
    private String resolveHttpMethod(Integer type, String httpMethod) {
        if (Objects.isNull(type) || (type != 2 && type != 3) || StringUtils.isBlank(httpMethod)) {
            return null;
        }
        String method = StringUtils.upperCase(StringUtils.trim(httpMethod));
        if (!StringUtils.equalsAny(method, "GET", "POST", "PUT", "DELETE", "PATCH")) {
            throw new BizException("非法的请求方法，仅支持 GET/POST/PUT/DELETE/PATCH");
        }
        return method;
    }

    private List<MenuInfoBo> flatten(List<MenuInfoBo> treeList) {
        List<MenuInfoBo> flatList = new ArrayList<>();
        flatten(treeList, flatList);
        return flatList;
    }

    private void flatten(List<MenuInfoBo> treeList, List<MenuInfoBo> flatList) {
        if (CollectionUtils.isEmpty(treeList)) {
            return;
        }
        for (MenuInfoBo node : treeList) {
            flatList.add(node);
            flatten(node.getChildren(), flatList);
        }
    }

    private Set<String> collectDescendantCodes(MenuInfoBo rootNode) {
        Set<String> codeSet = new HashSet<>();
        collectDescendantCodes(rootNode, codeSet);
        return codeSet;
    }

    private void collectDescendantCodes(MenuInfoBo node, Set<String> codeSet) {
        if (CollectionUtils.isEmpty(node.getChildren())) {
            return;
        }
        for (MenuInfoBo child : node.getChildren()) {
            codeSet.add(child.getMenuCode());
            collectDescendantCodes(child, codeSet);
        }
    }

    private ResourceNodeResponse toNodeResponse(MenuInfoBo bo, Map<String, Long> codeIdMap) {
        ResourceNodeResponse response = new ResourceNodeResponse();
        response.setId(bo.getId());
        if (!StringUtils.equals(bo.getParentMenuCode(), ROOT_PARENT_CODE)) {
            response.setParentId(codeIdMap.get(bo.getParentMenuCode()));
        }
        response.setType(TYPE_NAME_MAP.getOrDefault(bo.getType(), "menu"));
        response.setName(bo.getMenuName());
        response.setCode(bo.getMenuCode());
        response.setPath(bo.getPath());
        response.setHttpMethod(bo.getHttpMethod());
        response.setSort(bo.getSort());
        //menu_info 表暂无状态列，统一视为启用
        response.setStatus(1);
        response.setCreatedAt(WebDateUtils.format(bo.getCreateTime()));
        if (CollectionUtils.isNotEmpty(bo.getChildren())) {
            List<ResourceNodeResponse> children = new ArrayList<>();
            for (MenuInfoBo child : bo.getChildren()) {
                children.add(toNodeResponse(child, codeIdMap));
            }
            response.setChildren(children);
        }
        return response;
    }
}
