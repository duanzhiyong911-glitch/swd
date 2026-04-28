package com.swd.ljdw.user.controller;

import cn.hutool.core.collection.ListUtil;
import com.swd.ljdw.api.feign.device.RemoteCarService;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.dto.MenuDelDto;
import com.swd.ljdw.user.entity.dto.MenuSaveDto;
import com.swd.ljdw.user.entity.dto.MenuUpdateDto;
import com.swd.ljdw.user.entity.dto.req.MenuTreeReq;
import com.swd.ljdw.user.entity.pojo.User;
import com.swd.ljdw.user.entity.vo.MenuTreeVo;
import com.swd.ljdw.user.entity.vo.MenuVo;
import com.swd.ljdw.user.service.MenuService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "菜单管理")
@RestController
@RequestMapping("/menu")
public class MenuController extends AbstractController {

    @Autowired
    private MenuService menuService;

    @ApiOperation("新增菜单")
    @PostMapping("/save")
    public JsonResult<Void> save(@RequestBody MenuSaveDto saveDto) {
        menuService.save(saveDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("修改菜单")
    @PostMapping("/update")
    public JsonResult<Void> update(@RequestBody MenuUpdateDto updateDto) {
        menuService.update(updateDto);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "删除菜单")
    @PostMapping("/delete")
    public JsonResult<Void> delete(@RequestBody MenuDelDto delDto) {
        User user = getUser();

        menuService.delete(delDto, user);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("获取菜单信息")
    @GetMapping(value = "/info")
    public JsonResult<MenuVo> info(@RequestParam Long menuId) {
        MenuVo menuVo = menuService.getById(menuId);
        return JsonResponseUtil.succ(menuVo);
    }

    @ApiOperation("获取角色所拥有的所有菜单")
    @GetMapping("/nav/all")
    public JsonResult<List<MenuVo>> navAll() {
        TokenUser user = getTokenUser();
        List<MenuVo> menuVoList = menuService.getRoleMenuByUser(user);
        return JsonResponseUtil.succ(menuVoList);
    }

    @ApiOperation("获取所有菜单列表")
    @GetMapping("/list")
    public JsonResult<List<MenuVo>> list() {
        List<MenuVo> menuVoList = menuService.list();
        return JsonResponseUtil.succ(menuVoList);

    }

    @ApiOperation("获取所有菜单列表,用于开放给用户帮助中心")
    @PostMapping("/getMenuTree")
    public JsonResult<List<MenuTreeVo>> getMenuTree(@RequestBody MenuTreeReq menuTreeReq) {
        menuTreeReq.setMenuTypes(ListUtil.of(1,2));
        List<MenuTreeVo> menuVoList = menuService.getMenuTreeForHelpCenter(menuTreeReq);
        return JsonResponseUtil.succ(menuVoList);
    }

//    @ApiOperation(value = "选择菜单", notes = "添加、修改菜单时选择菜单")
//    @GetMapping("/select")
//    public JsonResult select() {
//        //查询列表数据
//        List<Menu> menuList = menuService.queryNotButtonList();
//
//        //添加顶级菜单
//        Menu root = new Menu();
//        root.setMenuId(0L);
//        root.setName("一级菜单");
//        root.setParentId(-1L);
//        root.setOpen(true);
//        menuList.add(root);
//
//        return JsonResponseUtil.succ(menuList);
//    }


//    /**
//     * 刷新本地权限缓存..
//     *
//     * @author: saiuna
//     * @Date: 2020/9/24  15:31
//     */
//    @ApiOperation("刷新本地权限缓存")
//    @ApiImplicitParam(name = "perm", value = "权限标识", required = true, dataType = "String", paramType = "query")
//    @RequestMapping(value = "/refresh", method = {RequestMethod.GET, RequestMethod.POST})
////    @RequiresPermissions("sys:menu:delete")
//    public JsonResult delete(String perm) {
//        //多实例 可以转为 广播执行
//        User user = getUser();
//        Set<String> permission = new HashSet<>();
//        if (StringUtil.isBlank(perm)) {
//            return JsonResponseUtil.fail(DetailedErrorType.PARAM_IS_NULL);
//        }
//        switch (perm) {
//            case RoleConstant.ADMIN:
//                PermissionBuffer.getInstance().refreshAdmin();
//                permission = PermissionBuffer.getInstance().getAdminPermission();
//                break;
//            case RoleConstant.BUSINESS:
//                PermissionBuffer.getInstance().refreshBussiness();
//                permission = PermissionBuffer.getInstance().getBussinessPermission();
//                break;
//            case RoleConstant.DEFAULT:
//                PermissionBuffer.getInstance().refreshDefaualt();
//                permission = PermissionBuffer.getInstance().getDefaultPermission();
//                break;
//            case RoleConstant.NORMAL:
//                PermissionBuffer.getInstance().refreshNormal();
//                permission = PermissionBuffer.getInstance().getNormalPermission();
//                break;
//            case RoleConstant.VIRTUAL:
//                PermissionBuffer.getInstance().refreshVirtual();
//                permission = PermissionBuffer.getInstance().getOldVirtualPermission();
//                break;
//            case RoleConstant.MANAGER:
//                PermissionBuffer.getInstance().refreshManager();
//                permission = PermissionBuffer.getInstance().getManagerPermission();
//                break;
//            case RoleConstant.FINANCE:
//                PermissionBuffer.getInstance().refreshFinance();
//                permission = PermissionBuffer.getInstance().getCarFinancePermission();
//                break;
//            case RoleConstant.CLIENT:
//                PermissionBuffer.getInstance().refreshClient();
//                permission = PermissionBuffer.getInstance().getClientPermission();
//                break;
//            case RoleConstant.VIDEO_DEFAULT:
//                PermissionBuffer.getInstance().refreshVideoPermission();
//                permission = PermissionBuffer.getInstance().getVideoPermission();
//                break;
//
//            case "all":
//                PermissionBuffer.getInstance().refreshAll();
//                permission.add("update all buffer role permission, saiuna");
//                break;
//            default:
//                permission.add("R U drunk!?");
//                break;
//        }
//        log.info("更新 {} 的本地缓存权限, 执行人： {}", perm, user.getUserName());
//        JsonResult result = JsonResponseUtil.succ(permission);
//        result.setTotal(permission.size());
//        return result;
//    }


}
