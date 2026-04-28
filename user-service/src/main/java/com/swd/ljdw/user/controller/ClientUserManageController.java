package com.swd.ljdw.user.controller;

import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.entity.pojo.ToClientUser;
import com.swd.ljdw.user.entity.pojo.user.*;
import com.swd.ljdw.user.service.ToClientUserService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Api(tags = "C端APP-用户管理")
@RestController
@RequestMapping("/toClient/userManage")
public class ClientUserManageController extends AbstractController {
    @Autowired
    private ToClientUserService toClientUserService;

    @ApiOperation("列表查询(1.4.0)")
    @PostMapping(value = "/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientUserVO>> list(@RequestBody ClientUserListDto clientUserListDto){
        ToClientUser toClientUser = getToClientUser();
      return toClientUserService.list(clientUserListDto,toClientUser);
    }

    @ApiOperation("禁用/启用(1.4.0)")
    @PostMapping(value = "/enable", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult enable(@RequestBody ToClientUserEnableDto toClientUserEnableDto){
        int i= toClientUserService.enable(toClientUserEnableDto);
        return JsonResponseUtil.succ(i);
    }

    @ApiOperation("硬件列表(1.4.0)")
    @GetMapping(value = "/listDevice", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "serviceProviderId", value = "服务商id", dataType = "Long"),
            @ApiImplicitParam(name = "userId", value = "C端用户id", dataType = "Long")
    })
    public JsonResult<List<DeviceListVO>> listDevice(@RequestParam Long serviceProviderId,
                                                     @RequestParam Long userId){
        return toClientUserService.listDevice(serviceProviderId,userId);
    }

    @ApiOperation("更新最后登录时间(1.4.0)")
    @PostMapping(value = "/updateLastLoginTime", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult updateLastLoginTime(){
        ToClientUser toClientUser = getToClientUser();
        toClientUserService.updateLastLoginTime(toClientUser);
        return JsonResponseUtil.succ();
    }


    @ApiOperation("查询用户列表信息(国际1.0)")
    @PostMapping(value = "/abroad/list", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult<List<ToClientUserVO>> abroadList(@RequestBody ClientAbroadUserListDto toClientAbroadUserListDto) {
        return toClientUserService.abroadList(toClientAbroadUserListDto);
    }

    @ApiOperation("用户绑定设备列表(国际1.0)")
    @GetMapping(value = "/abroad/listDevice", produces = MediaType.APPLICATION_JSON_VALUE)
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "serviceProviderId", value = "服务商id", dataType = "Long"),
            @ApiImplicitParam(name = "userId", value = "C端用户id", dataType = "Long")
    })
    public JsonResult<List<DeviceListVO>> abroadListDevice(@RequestParam Long serviceProviderId,
                                                           @RequestParam Long userId) {
        return toClientUserService.abroadListDevice(serviceProviderId, userId);
    }


}
