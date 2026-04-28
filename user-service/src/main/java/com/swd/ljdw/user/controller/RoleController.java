package com.swd.ljdw.user.controller;

import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.MenuBusinessEnum;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.constant.RoleConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.convertor.RoleConvertor;
import com.swd.ljdw.user.entity.dto.RoleDelDto;
import com.swd.ljdw.user.entity.dto.RoleQueryDto;
import com.swd.ljdw.user.entity.dto.RoleSaveDto;
import com.swd.ljdw.user.entity.dto.RoleUpdateDto;
import com.swd.ljdw.user.entity.dto.res.role.EnterpriseRoleResDto;
import com.swd.ljdw.user.entity.dto.res.role.GetRoleMenuResDto;
import com.swd.ljdw.user.entity.po.Role;
import com.swd.ljdw.user.entity.vo.EntTypeSuperAdminRoleVo;
import com.swd.ljdw.user.entity.vo.RoleVo;
import com.swd.ljdw.user.service.RoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author zcone
 */
@Api(tags = "角色管理")
@RestController
@RequestMapping("/role")
public class RoleController extends AbstractController {

    @Autowired
    private RoleService roleService;

    @ApiOperation("新增角色")
    @OperationLog(module = BusinessType.ROLE, action = OperationType.INSERT)
    @PostMapping(value = "/save")
    public JsonResult<Void> save(@RequestBody RoleSaveDto saveDto) {
        TokenUser user = getTokenUser();
        Assert.isNotBank(saveDto.getRoleName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(saveDto.getDataPerm(), DetailedErrorType.PARAM_IS_NULL);
        roleService.save(saveDto, user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("更新角色")
    @OperationLog(module = BusinessType.ROLE, action = OperationType.UPDATE)
    @PostMapping(value = "/update")
    public JsonResult<Void> update(@RequestBody RoleUpdateDto updateDto) {
        TokenUser user = getTokenUser();
        Assert.notNull(updateDto.getRoleId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.isNotBank(updateDto.getRoleName(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(updateDto.getDataPerm(), DetailedErrorType.PARAM_IS_NULL);
        roleService.update(updateDto, user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据角色id查询")
    @GetMapping(value = "/getById")
    public JsonResult<RoleVo> getById(@RequestParam Long roleId) {
        Role role = roleService.getByRoleId(roleId);
        RoleVo roleVo = RoleConvertor.INSTANCE.poToVo(role);
        return JsonResponseUtil.succ(roleVo);
    }

    @ApiOperation("查询角色列表")
    @PostMapping(value = "/getList")
    public JsonResult<List<RoleVo>> getList(@RequestBody RoleQueryDto queryDto) {
        List<Role> roleList = roleService.getList(queryDto);
        List<RoleVo> roleVoList = RoleConvertor.INSTANCE.poListToVoList(roleList);
        return JsonResponseUtil.succ(roleVoList);
    }

    @ApiOperation("删除角色")
    @OperationLog(module = BusinessType.ROLE, action = OperationType.DELETE)
    @PostMapping(value = "/delete")
    public JsonResult<List<RoleVo>> delete(@RequestBody RoleDelDto delDto) {
        Assert.notNull(delDto.getRoleId(), DetailedErrorType.PARAM_IS_NULL);
        roleService.delete(delDto.getRoleId());
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "查询角色列表", notes = "用于新增或修改成员选择角色，返回不包含超管")
    @ApiImplicitParam(name = "queryStr", value = "查询字符串")
    @GetMapping("/getRoleList")
    public JsonResult<List<RoleVo>> getRoleList(@RequestParam(value = "queryStr", required = false) String queryStr) {
        TokenUser user = getTokenUser();
        List<RoleVo> roleList = roleService.getRoleList(queryStr, user.getRoleId());
        roleList = roleList.stream()
                .filter(role -> !RoleConstant.RoleType.SUPER_ADMIN.isMatch(role.getType()))
                .collect(Collectors.toList());
        return JsonResponseUtil.succ(roleList);
    }

    @ApiOperation("角色管理列表")
    @GetMapping("/getEnterpriseRoleList")
    public JsonResult<List<EnterpriseRoleResDto>> getEnterpriseRoleList(@RequestParam(required = false,defaultValue = "1") Integer pageIndex,
                                                                        @RequestParam(required = false,defaultValue = "20") Integer pageSize) {
        return roleService.getEnterpriseRoleList(pageIndex, pageSize);
    }

    @ApiOperation("角色功能权限列表")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "roleId", value = "角色id", required = true),
            @ApiImplicitParam(name = "menuBusinessType", value = "客户端类型, 传值pc 或 app", required = true),
    })
    @GetMapping("/getRoleMenuList")
    public JsonResult<List<GetRoleMenuResDto>> getRoleMenuList(@RequestParam(required = false) Long roleId, @RequestParam("menuBusinessType") String menuBusinessType) {
        Assert.notNull(menuBusinessType, DetailedErrorType.PARAM_IS_NULL);
        if (Objects.isNull(roleId)) {
            roleId = getTokenUser().getRoleId();
        }
        return JsonResponseUtil.succ(roleService.getRoleMenuList(roleId, MenuBusinessEnum.getMenuBusinessByMenuBusinessType(menuBusinessType, getTokenUser().getBuzType())));
    }

    @ApiOperation("获取客户类型超管列表")
    @GetMapping("/getSuperAdminListOfEntType")
    public JsonResult<List<EntTypeSuperAdminRoleVo>> getSuperAdminListOfEntType() {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(roleService.getSuperAdminListOfEntType(user.getBuzType(), user.getLang()));
    }
}
