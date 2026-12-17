package com.keeay.anepoch.backend.web.controller.admin.user;

import com.keeay.anepoch.base.commons.base.page.CommonPage;
import com.keeay.anepoch.base.commons.exception.BizException;
import com.keeay.anepoch.backend.biz.organizationinfo.OrganizationInfoBiz;
import com.keeay.anepoch.backend.biz.organizationinfo.bo.OrganizationInfoBo;
import com.keeay.anepoch.backend.biz.roleinfo.RoleInfoBiz;
import com.keeay.anepoch.backend.biz.roleinfo.bo.RoleInfoBo;
import com.keeay.anepoch.backend.biz.userinfo.UserInfoBiz;
import com.keeay.anepoch.backend.biz.userinfo.bo.UserInfoBo;
import com.keeay.anepoch.backend.web.controller.admin.common.PageResponse;
import com.keeay.anepoch.backend.web.controller.admin.common.WebDateUtils;
import com.keeay.anepoch.backend.web.controller.admin.user.request.UserResetPasswordRequest;
import com.keeay.anepoch.backend.web.controller.admin.user.request.UserSaveRequest;
import com.keeay.anepoch.backend.web.controller.admin.user.response.UserItemResponse;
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
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 系统管理-用户接口，路径与字段对齐 anepoch-fe /api/admin/user
 *
 * @author pany
 */
@RestController
@RequestMapping("api/admin/users")
public class UserAdminController {

    /**
     * 前端无密码录入入口，新增用户使用初始密码
     */
    private static final String DEFAULT_LOGIN_PASSWORD = "123456";

    @Resource
    private UserInfoBiz userInfoBiz;
    @Resource
    private RoleInfoBiz roleInfoBiz;
    @Resource
    private OrganizationInfoBiz organizationInfoBiz;

    /**
     * 分页查询用户
     */
    @GetMapping("pageList")
    public PageResponse<UserItemResponse> pageList(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "10") Integer pageSize,
                                                   @RequestParam(required = false) String keyword,
                                                   @RequestParam(required = false) Integer status) {
        UserInfoBo queryBo = new UserInfoBo();
        queryBo.setCurrentPage(page.longValue());
        queryBo.setPageSize(pageSize.longValue());
        if (StringUtils.isNotBlank(keyword)) {
            queryBo.setKeyword(keyword.trim());
        }
        if (Objects.nonNull(status)) {
            queryBo.setActiveStatus(status == 1);
        }
        CommonPage<UserInfoBo> pageResult = userInfoBiz.pageList(queryBo);
        List<UserItemResponse> responseList = pageResult.getDataList().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return PageResponse.of(responseList, pageResult.getTotalCount());
    }

    /**
     * 新增用户
     */
    @PostMapping("add")
    public void add(@RequestBody UserSaveRequest request) {
        userInfoBiz.add(buildSaveBo(request, false));
    }

    /**
     * 编辑用户
     */
    @PutMapping("editById")
    public void editById(@RequestBody UserSaveRequest request) {
        if (Objects.isNull(request.getId())) {
            throw new BizException("用户id不能为空");
        }
        userInfoBiz.editById(buildSaveBo(request, true));
    }

    /**
     * 重置用户密码
     */
    @PostMapping("resetPassword")
    public void resetPassword(@RequestBody UserResetPasswordRequest request) {
        if (Objects.isNull(request.getId())) {
            throw new BizException("用户id不能为空");
        }
        if (StringUtils.isBlank(request.getPassword())) {
            throw new BizException("新密码不能为空");
        }
        UserInfoBo userInfoBo = new UserInfoBo();
        userInfoBo.setId(request.getId());
        userInfoBo.setLoginPwd(request.getPassword());
        userInfoBiz.resetPassword(userInfoBo);
    }

    /**
     * 删除用户
     */
    @DeleteMapping("remove")
    public void remove(@RequestParam Long id) {
        UserInfoBo userInfoBo = userInfoBiz.fetchDetailById(id);
        if (Objects.isNull(userInfoBo)) {
            throw new BizException("用户不存在");
        }
        userInfoBiz.removeByUserCode(userInfoBo.getUserCode());
    }

    private UserInfoBo buildSaveBo(UserSaveRequest request, boolean edit) {
        UserInfoBo bo = new UserInfoBo();
        bo.setId(request.getId());
        bo.setLoginName(StringUtils.trim(request.getUsername()));
        bo.setUserName(StringUtils.trim(request.getNickname()));
        bo.setEmail(StringUtils.trim(request.getEmail()));
        bo.setPhone(StringUtils.trim(request.getPhone()));
        if (StringUtils.isNotBlank(request.getDept())) {
            bo.setOrganizationCode(resolveOrganizationCode(request.getDept()));
        }
        if (Objects.nonNull(request.getStatus())) {
            bo.setActiveStatus(request.getStatus() == 1);
        }
        bo.setGender(Boolean.TRUE);
        bo.setRoleCodeList(resolveRoleCodes(request.getRoleIds()));
        if (!edit) {
            bo.setLoginPwd(DEFAULT_LOGIN_PASSWORD);
            bo.setCreateTime(new java.util.Date());
            bo.setCreateUser(currentUserName());
        }
        return bo;
    }

    private String currentUserName() {
        return com.keeay.anepoch.backend.commons.context.UserContext.getUser().getUserName();
    }

    /**
     * 组织名称 -> 组织编码
     */
    private String resolveOrganizationCode(String organizationName) {
        List<OrganizationInfoBo> allOrganizationList = loadAllOrganizations();
        return allOrganizationList.stream()
                .filter(data -> StringUtils.equals(data.getName(), organizationName))
                .map(OrganizationInfoBo::getCode)
                .findFirst()
                .orElseThrow(() -> new BizException("所选组织不存在"));
    }

    /**
     * 角色 id 集合 -> 角色编码集合
     */
    private List<String> resolveRoleCodes(List<Long> roleIds) {
        if (CollectionUtils.isEmpty(roleIds)) {
            return Collections.emptyList();
        }
        Map<Long, RoleInfoBo> roleMap = roleInfoBiz.list(new RoleInfoBo()).stream()
                .collect(Collectors.toMap(RoleInfoBo::getId, Function.identity(), (k, v) -> k));
        List<String> roleCodeList = new ArrayList<>();
        for (Long roleId : roleIds) {
            RoleInfoBo roleInfoBo = roleMap.get(roleId);
            if (Objects.isNull(roleInfoBo)) {
                throw new BizException("所选角色不存在");
            }
            roleCodeList.add(roleInfoBo.getRoleCode());
        }
        return roleCodeList;
    }

    private List<OrganizationInfoBo> loadAllOrganizations() {
        List<OrganizationInfoBo> treeList = organizationInfoBiz.getTreeList(new OrganizationInfoBo());
        List<OrganizationInfoBo> flatList = new ArrayList<>();
        flattenOrganizations(treeList, flatList);
        return flatList;
    }

    private void flattenOrganizations(List<OrganizationInfoBo> treeList, List<OrganizationInfoBo> flatList) {
        if (CollectionUtils.isEmpty(treeList)) {
            return;
        }
        for (OrganizationInfoBo node : treeList) {
            flatList.add(node);
            flattenOrganizations(node.getChildren(), flatList);
        }
    }

    private UserItemResponse toResponse(UserInfoBo bo) {
        UserItemResponse response = new UserItemResponse();
        response.setId(bo.getId());
        response.setUsername(bo.getLoginName());
        response.setNickname(bo.getUserName());
        response.setEmail(bo.getEmail());
        response.setPhone(bo.getPhone());
        response.setDept(bo.getOrganizationName());
        if (CollectionUtils.isNotEmpty(bo.getRoleList())) {
            response.setRoleIds(bo.getRoleList().stream()
                    .map(RoleInfoBo::getId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList()));
        } else {
            response.setRoleIds(Collections.emptyList());
        }
        response.setStatus(Boolean.TRUE.equals(bo.getActiveStatus()) ? 1 : 0);
        response.setCreatedAt(WebDateUtils.format(bo.getCreateTime()));
        return response;
    }
}
