package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.device.RemoteStructureService;
import com.swd.ljdw.api.feign.user.RemoteEnterpriseService;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupReqDto;
import com.swd.ljdw.api.pojo.device.RemoteGetCarGroupResDto;
import com.swd.ljdw.api.pojo.device.api.RemoteTreeCarGroup;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteTreeUser;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.api.pojo.device.RemoteUserTreeDto;
import com.swd.ljdw.api.pojo.general.CarGroupStructBo;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.controller.AbstractController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.lang.reflect.InvocationTargetException;
import java.util.List;

/**
 * @author LSY
 * @since 2025/2/18
 */
@Api(tags = "开放api获取结构")
@Slf4j
@RestController
@RequestMapping("openapi/structure")
public class OpenApiStructureController extends AbstractController {

    @Autowired
    private RemoteStructureService remoteStructureService;
    @Autowired
    private RemoteEnterpriseService remoteEnterpriseService;

    /* 根据用户id查询直属车辆 和状态*/
    @ApiOperation(value = "获取车辆分组结构和最后状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetUserId", value = "目标用户编号（默认自身）", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "groupId", value = "分组id（不传为默认分组）", dataType = "Long", paramType = "query"),
            @ApiImplicitParam(name = "orderType", value = "1按设备名排序，默认按速度排序", dataType = "Boolean", paramType = "query"),
            @ApiImplicitParam(name = "statusFlag", value = "false不需要车辆及状态信息，默认true", dataType = "Boolean", paramType = "query"),
            @ApiImplicitParam(name = "mapType", value = "源类型0：原始经纬度； 1：百度经纬度（默认）； 2：谷歌经纬度（高德、腾讯、搜搜）", dataType = "int", paramType = "query"),
            @ApiImplicitParam(name = "carId", value = "查询指定的车辆, 会在原基础上额外补充该车辆", dataType = "long", paramType = "query")
    })
    @RequestMapping(value = "/getCarGroupAndStatus",produces = "application/json;charset=UTF-8",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteGetCarGroupResDto>> getCarGroupAndStatus(Long targetUserId, @RequestParam(defaultValue = "0") Long groupId, Integer mapType,
                                           Integer orderType, Boolean statusFlag, Long carId) {
        TokenUser user = getTokenUser();
        if (targetUserId == null) {
            targetUserId = user.getEntId();
        }
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        if (statusFlag == null) {
            statusFlag = true;
        }
        RemoteGetCarGroupReqDto remoteGetCarGroupReqDto = new RemoteGetCarGroupReqDto();
        remoteGetCarGroupReqDto.setTargetEntId(targetUserId);
        remoteGetCarGroupReqDto.setGroupId(groupId);
        remoteGetCarGroupReqDto.setMapType(mapType);
        remoteGetCarGroupReqDto.setOrderType(orderType);
        remoteGetCarGroupReqDto.setStatusFlag(statusFlag);
        remoteGetCarGroupReqDto.setCarId(carId);
        remoteGetCarGroupReqDto.setSubFlag(false);
        return remoteStructureService.getCarGroupAndStatusV2(remoteGetCarGroupReqDto);
    }
    
    /* 根据用户id查询直属车辆 */
    @ApiOperation("获取车辆分组结构")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "展开用户id（默认当前用户）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "format", value = "是否格式化数据", required = false, dataType = "Boolean")
    })
    @RequestMapping(value = "/getCarGroup", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getCarGroup(String token, Long targetUserId, Boolean format) {
        return remoteStructureService.getCarGroupFeign(targetUserId, format);
    }

    @ApiOperation(value = "查询用户父节点数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token", required = true, dataTypeClass = String.class),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户ID", required = true, dataTypeClass = Long.class)
    })
    @RequestMapping(value = "/getParentUserTree",method = {RequestMethod.POST,RequestMethod.GET})
    public JsonResult<List<User>> getParentUserTree(String token, Long targetUserId) {
        TokenUser user = getTokenUser();
        Assert.notNull(targetUserId, ErrorTranslateCode.USER_ID_ISNULL);
        return remoteStructureService.getParentUserTree(user.getEntId(), targetUserId);
    }

    @ApiOperation(value = "获取用户树结构",notes = "获取用户树结构")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetUserId", value = "展开用户id（默认当前用户）", required = false, dataType = "Long"),
            @ApiImplicitParam(name = "token", value = "token", required = false, dataType = "String")
    })
    @GetMapping (value = "/getChildStruct")
    public JsonResult<List<RemoteUserTreeDto>> getChildStruct (@RequestParam (value = "targetUserId",required = false) Long targetUserId,
            @RequestParam (value = "token", required = false) String token) {

        return remoteEnterpriseService.getChildStruct(targetUserId);
    }


//    @ApiOperation("获取用户树信息")
//    @ApiImplicitParams({
//            @ApiImplicitParam(name = "targetUserId",value = "目标用户ID",required = false,example = "1"),
//    })    @PostMapping("/getChildStructure")
//
//    public JsonResult<List<RemoteTreeUser>> getChildStructure(Long targetUserId) {
//        return remoteEnterpriseService.getChildStructureApi(targetUserId);
//    }



    @ApiOperation("根据用户id查询直属车辆和状态（多分组模式+展示下级模式）")
    @ApiImplicitParam(name = "CarGroupStructBo", value = "车辆查询参数", required = true, dataTypeClass = CarGroupStructBo.class)
    @PostMapping("/queryCarsStatusByUser")
    public JsonResult queryCarsStatusByUser(@RequestBody CarGroupStructBo carGroupStruct){
        return remoteStructureService.queryCarsStatusByUserFeign(carGroupStruct);
    }

}
