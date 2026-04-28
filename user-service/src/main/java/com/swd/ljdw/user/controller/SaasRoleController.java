package com.swd.ljdw.user.controller;


import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.req.role.SaasRoleDTO;
import com.swd.ljdw.user.entity.po.SaasMenu;
import com.swd.ljdw.user.entity.po.SaasRole;
import com.swd.ljdw.user.entity.vo.SaasRoleMenuVo;
import com.swd.ljdw.user.service.SaasRoleService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "SaaS-角色菜单")
@RestController
@RequestMapping("/saas/role")
public class SaasRoleController {
    @Autowired
    private SaasRoleService saasRoleService;

    @ApiOperation("获取角色列表")
    @PostMapping("/getRoleList")
    public JsonResult<List<SaasRole>> getRoleList(@RequestBody SaasRoleDTO saasRoleDTO){
        List<SaasRole> role = saasRoleService.getRole(saasRoleDTO);
        return JsonResponseUtil.succ(role);
    }

    @ApiOperation("获取全部菜单列表")
    @GetMapping("/allMenu")
    public JsonResult<List<SaasMenu>> getMenuList(){
        List<SaasMenu> role = saasRoleService.getMenuList();
        return JsonResponseUtil.succ(role);
    }

    @ApiOperation("获取角色菜单列表")
    @GetMapping("/roleMenu")
    public JsonResult<SaasRoleMenuVo> getRoleMenuList(Long roleId){
        SaasRoleMenuVo role = saasRoleService.getRoleMenuList(roleId);
        return JsonResponseUtil.succ(role);
    }


}
