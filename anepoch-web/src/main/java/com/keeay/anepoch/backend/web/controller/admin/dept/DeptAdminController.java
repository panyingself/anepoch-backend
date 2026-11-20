package com.keeay.anepoch.backend.web.controller.admin.dept;

import com.keeay.anepoch.base.commons.exception.BizException;
import com.keeay.anepoch.backend.biz.organizationinfo.OrganizationInfoBiz;
import com.keeay.anepoch.backend.biz.organizationinfo.bo.OrganizationInfoBo;
import com.keeay.anepoch.backend.biz.userinfo.UserInfoBiz;
import com.keeay.anepoch.backend.biz.userinfo.bo.UserInfoBo;
import com.keeay.anepoch.backend.web.controller.admin.common.WebDateUtils;
import com.keeay.anepoch.backend.web.controller.admin.dept.request.DeptMemberSaveRequest;
import com.keeay.anepoch.backend.web.controller.admin.dept.request.DeptSaveRequest;
import com.keeay.anepoch.backend.web.controller.admin.dept.response.DeptMemberResponse;
import com.keeay.anepoch.backend.web.controller.admin.dept.response.DeptNodeResponse;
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
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 系统管理-组织接口，路径与字段对齐 anepoch-fe /api/admin/dept
 *
 * @author pany
 */
@RestController
@RequestMapping("api/admin")
public class DeptAdminController {

    /**
     * 组织树根节点父编码
     */
    private static final String ROOT_PARENT_CODE = "-1";

    /**
     * 组织成员初始密码
     */
    private static final String DEFAULT_MEMBER_PASSWORD = "123456";

    @Resource
    private OrganizationInfoBiz organizationInfoBiz;
    @Resource
    private UserInfoBiz userInfoBiz;

    /**
     * 查询组织树
     */
    @GetMapping("depts/tree")
    public List<DeptNodeResponse> tree() {
        List<OrganizationInfoBo> treeList = organizationInfoBiz.getTreeList(new OrganizationInfoBo());
        if (CollectionUtils.isEmpty(treeList)) {
            return Collections.emptyList();
        }
        //code -> id，用于将父编码转换为父 id
        Map<String, Long> codeIdMap = flatten(treeList).stream()
                .collect(Collectors.toMap(OrganizationInfoBo::getCode, OrganizationInfoBo::getId, (k, v) -> k));
        return treeList.stream()
                .map(node -> toNodeResponse(node, codeIdMap))
                .collect(Collectors.toList());
    }

    /**
     * 新增组织
     */
    @PostMapping("depts/add")
    public void add(@RequestBody DeptSaveRequest request) {
        OrganizationInfoBo bo = new OrganizationInfoBo();
        bo.setName(StringUtils.trim(request.getName()));
        bo.setCode(StringUtils.trim(request.getCode()));
        bo.setParentCode(resolveParentCode(request.getParentId(), null));
        bo.setShowOrder(request.getSort());
        if (Objects.nonNull(request.getStatus())) {
            bo.setActiveStatus(request.getStatus() == 1);
        }
        bo.setCreateTime(new java.util.Date());
        bo.setCreateUser(com.keeay.anepoch.backend.commons.context.UserContext.getUser().getUserName());
        organizationInfoBiz.add(bo);
    }

    /**
     * 根据id修改组织
     */
    @PutMapping("depts/editById")
    public void editById(@RequestBody DeptSaveRequest request) {
        if (Objects.isNull(request.getId())) {
            throw new BizException("组织id不能为空");
        }
        List<OrganizationInfoBo> flatList = flatten(organizationInfoBiz.getTreeList(new OrganizationInfoBo()));
        OrganizationInfoBo currentNode = flatList.stream()
                .filter(data -> Objects.equals(data.getId(), request.getId()))
                .findFirst()
                .orElseThrow(() -> new BizException("组织不存在"));
        String parentCode = resolveParentCode(request.getParentId(), flatList);
        //防环：上级不能是自身
        if (StringUtils.equals(parentCode, currentNode.getCode())) {
            throw new BizException("上级组织不能是自身");
        }
        //防环：上级不能是自身子孙
        Set<String> descendantCodeSet = collectDescendantCodes(currentNode);
        if (descendantCodeSet.contains(parentCode)) {
            throw new BizException("不能移动到自身的子组织下");
        }
        OrganizationInfoBo bo = new OrganizationInfoBo();
        bo.setId(request.getId());
        bo.setName(StringUtils.trim(request.getName()));
        bo.setCode(currentNode.getCode());
        bo.setParentCode(parentCode);
        bo.setShowOrder(request.getSort());
        if (Objects.nonNull(request.getStatus())) {
            bo.setActiveStatus(request.getStatus() == 1);
        }
        organizationInfoBiz.editById(bo);
    }

    /**
     * 删除组织（存在下级组织时不允许删除）
     */
    @DeleteMapping("depts/remove")
    public void remove(@RequestParam Long id) {
        List<OrganizationInfoBo> flatList = flatten(organizationInfoBiz.getTreeList(new OrganizationInfoBo()));
        OrganizationInfoBo currentNode = flatList.stream()
                .filter(data -> Objects.equals(data.getId(), id))
                .findFirst()
                .orElseThrow(() -> new BizException("组织不存在"));
        boolean hasChildren = flatList.stream()
                .anyMatch(data -> StringUtils.equals(data.getParentCode(), currentNode.getCode()));
        if (hasChildren) {
            throw new BizException("存在下级组织，无法删除");
        }
        organizationInfoBiz.removeByCode(currentNode.getCode());
    }

    /**
     * 查询某组织下的成员列表
     */
    @GetMapping("depts/{id}/members/listMembers")
    public List<DeptMemberResponse> listMembers(@PathVariable Long id) {
        OrganizationInfoBo organization = requireOrganization(id);
        UserInfoBo queryBo = new UserInfoBo();
        queryBo.setOrganizationCode(organization.getCode());
        return userInfoBiz.list(queryBo).stream()
                .map(data -> toMemberResponse(data, id))
                .collect(Collectors.toList());
    }

    /**
     * 在指定组织下新增成员
     */
    @PostMapping("depts/{id}/members/addMember")
    public void addMember(@PathVariable Long id, @RequestBody DeptMemberSaveRequest request) {
        OrganizationInfoBo organization = requireOrganization(id);
        UserInfoBo bo = new UserInfoBo();
        bo.setOrganizationCode(organization.getCode());
        bo.setUserName(StringUtils.trim(request.getName()));
        bo.setRemark(request.getPosition());
        bo.setPhone(StringUtils.trim(request.getPhone()));
        bo.setEmail(StringUtils.trim(request.getEmail()));
        bo.setActiveStatus(Objects.isNull(request.getStatus()) || request.getStatus() == 1);
        bo.setGender(Boolean.TRUE);
        //成员录入没有登录名入口，生成唯一登录名并设置初始密码
        bo.setLoginName("M" + System.currentTimeMillis());
        bo.setLoginPwd(DEFAULT_MEMBER_PASSWORD);
        bo.setCreateTime(new java.util.Date());
        bo.setCreateUser(com.keeay.anepoch.backend.commons.context.UserContext.getUser().getUserName());
        userInfoBiz.add(bo);
    }

    /**
     * 删除组织成员
     */
    @DeleteMapping("dept-members/{memberId}/removeMember")
    public void removeMember(@PathVariable Long memberId) {
        UserInfoBo userInfoBo = userInfoBiz.fetchDetailById(memberId);
        if (Objects.isNull(userInfoBo)) {
            throw new BizException("成员不存在");
        }
        userInfoBiz.removeByUserCode(userInfoBo.getUserCode());
    }

    private OrganizationInfoBo requireOrganization(Long id) {
        return flatten(organizationInfoBiz.getTreeList(new OrganizationInfoBo())).stream()
                .filter(data -> Objects.equals(data.getId(), id))
                .findFirst()
                .orElseThrow(() -> new BizException("组织不存在"));
    }

    /**
     * parentId -> parentCode，根节点为 -1
     *
     * @param flatList 编辑场景传入全量平铺列表用于校验上级存在性
     */
    private String resolveParentCode(Long parentId, List<OrganizationInfoBo> flatList) {
        if (Objects.isNull(parentId)) {
            return ROOT_PARENT_CODE;
        }
        List<OrganizationInfoBo> targetList = Objects.isNull(flatList)
                ? flatten(organizationInfoBiz.getTreeList(new OrganizationInfoBo()))
                : flatList;
        OrganizationInfoBo parentNode = targetList.stream()
                .filter(data -> Objects.equals(data.getId(), parentId))
                .findFirst()
                .orElseThrow(() -> new BizException("上级组织不存在"));
        return parentNode.getCode();
    }

    private List<OrganizationInfoBo> flatten(List<OrganizationInfoBo> treeList) {
        List<OrganizationInfoBo> flatList = new ArrayList<>();
        flatten(treeList, flatList);
        return flatList;
    }

    private void flatten(List<OrganizationInfoBo> treeList, List<OrganizationInfoBo> flatList) {
        if (CollectionUtils.isEmpty(treeList)) {
            return;
        }
        for (OrganizationInfoBo node : treeList) {
            flatList.add(node);
            flatten(node.getChildren(), flatList);
        }
    }

    private Set<String> collectDescendantCodes(OrganizationInfoBo rootNode) {
        Set<String> codeSet = new HashSet<>();
        collectDescendantCodes(rootNode, codeSet);
        return codeSet;
    }

    private void collectDescendantCodes(OrganizationInfoBo node, Set<String> codeSet) {
        if (CollectionUtils.isEmpty(node.getChildren())) {
            return;
        }
        for (OrganizationInfoBo child : node.getChildren()) {
            codeSet.add(child.getCode());
            collectDescendantCodes(child, codeSet);
        }
    }

    private DeptNodeResponse toNodeResponse(OrganizationInfoBo bo, Map<String, Long> codeIdMap) {
        DeptNodeResponse response = new DeptNodeResponse();
        response.setId(bo.getId());
        if (!StringUtils.equals(bo.getParentCode(), ROOT_PARENT_CODE)) {
            response.setParentId(codeIdMap.get(bo.getParentCode()));
        }
        response.setName(bo.getName());
        response.setCode(bo.getCode());
        //organization_info 表暂无负责人/联系电话列
        response.setLeader(StringUtils.EMPTY);
        response.setPhone(StringUtils.EMPTY);
        response.setSort(bo.getShowOrder());
        response.setStatus(Boolean.TRUE.equals(bo.getActiveStatus()) ? 1 : 0);
        response.setCreatedAt(WebDateUtils.format(bo.getCreateTime()));
        if (CollectionUtils.isNotEmpty(bo.getChildren())) {
            response.setChildren(bo.getChildren().stream()
                    .map(child -> toNodeResponse(child, codeIdMap))
                    .collect(Collectors.toList()));
        }
        return response;
    }

    private DeptMemberResponse toMemberResponse(UserInfoBo bo, Long deptId) {
        DeptMemberResponse response = new DeptMemberResponse();
        response.setId(bo.getId());
        response.setDeptId(deptId);
        response.setName(bo.getUserName());
        response.setPosition(bo.getRemark());
        response.setPhone(bo.getPhone());
        response.setEmail(bo.getEmail());
        response.setStatus(Boolean.TRUE.equals(bo.getActiveStatus()) ? 1 : 0);
        return response;
    }
}
