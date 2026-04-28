package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.device.RemoteCarStatusService;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.CarStatusResDto;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.entity.pojo.CarStatus;
import com.swd.ljdw.general.util.StringUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @Description CarStatusController
 * @Author wangyi
 * @Date 2025-02-14
 */
@RestController
@Slf4j
@Api(value = "开放api车辆状态接口")
@RequestMapping("openapi/carStatus")
public class OpenApiCarStatusController extends AbstractController {

    @Autowired
    private RemoteCarStatusService remoteCarStatusService;

    @ApiOperation("获取车辆分组结构和最后状态(多分组模式/查看所有下级车辆（100以内）)")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carIds", value = "车辆id（多个逗号分隔）", required = true, dataType = "String", dataTypeClass = String.class),
            @ApiImplicitParam(name = "mapType", value = "源类型0：原始经纬度； 1：百度经纬度（默认）； 2：谷歌经纬度（高德、腾讯、搜搜）", dataType = "int", dataTypeClass = Integer.class)
    })
    @RequestMapping(value = "/getByCarIds", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<CarStatusResDto>> getByCarIds(
            @RequestParam("token") String token,
            @RequestParam("carIds") String carIds,
            @RequestParam(value = "mapType", required = false, defaultValue = "1") Integer mapType
    ) {
        Assert.hasLength(carIds, DetailedErrorType.PARAM_IS_NULL);
        List<Long> targetCarIds = StringUtil.getLongList(carIds);
        if(targetCarIds.size()>100) {
            throw new BaseException(DetailedErrorType.PARAM_LENGTH_ERROR);
        }
        return remoteCarStatusService.getStatusByCarIds(targetCarIds, mapType);
    }

    /* 根据用户id查询 */
    @ApiOperation("根据用户 id 获取车辆状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetUserId", value = "用户id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "地图类型 0-原始地图，1-百度地图，2-谷歌地图", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult getByUserId(String token, Long targetUserId, Integer mapType) {
        Assert.notNull(targetUserId, ErrorTranslateCode.USER_ID_ISNULL);
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        return remoteCarStatusService.getOpenCarStatusByUserId(targetUserId, mapType);
    }

    /* 根据群组id查询 */
    @ApiOperation(value = "根据群组id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户ID"),
            @ApiImplicitParam(name = "groupId", value = "分组ID"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/getByGroupId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarStatusDto>> getByGroupId(String token, Long targetUserId,
                                   @RequestParam(required = false,  defaultValue = "0") Long groupId,
                                   @RequestParam(required = false,  defaultValue = "1") Integer mapType) {
        TokenUser userToken = getTokenUser();
        if(targetUserId==null){
            targetUserId = userToken.getUserId();
        }
        return remoteCarStatusService.getStatusByGroupId(targetUserId, groupId, mapType);
    }

}
