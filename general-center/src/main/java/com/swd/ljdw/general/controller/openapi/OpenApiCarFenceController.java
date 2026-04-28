package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.alarm.RemoteCarFenceService;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.api.pojo.alarm.api.CarFenceEditVO;
import com.swd.ljdw.api.pojo.alarm.api.CarFenceVo;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceEditDto;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import com.swd.ljdw.general.controller.AbstractController;
import com.swd.ljdw.general.convertor.CarFenceConvertor;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * @author zcone
 */
@RestController
@Slf4j
@Api(value = "开放api车辆围栏接口")
@RequestMapping("openapi/carFence")
public class OpenApiCarFenceController extends AbstractController {

    @Autowired
    private RemoteCarFenceService remoteCarFenceService;

    @ApiOperation("根据用户id分页查询")
    @ApiImplicitParam(name = "fenceVo", value = "电子围栏入参", dataTypeClass = CarFenceVo.class)
    @RequestMapping(value = "/getByUserIdPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarFence>> getByUserIdPage(CarFenceVo fenceVo) {
        TokenUser user = getTokenUser();
        ObjectDto objectDto = UserUtils.getObjectDto(user);
        fenceVo.setObjectId(objectDto.getObjectId());
        fenceVo.setObjectType(objectDto.getObjectType());
        // 单个接口做版本控制，不影响其他接口
        if (StringUtils.isNotBlank(fenceVo.getVersion())) {
            fenceVo.setTypes(null);
        } else {
            //兼容 APP 2.2.0之前版本
            List<Integer> types = new ArrayList<>();
            types.add(0);
            types.add(1);
            fenceVo.setTypes(types);
        }
        return remoteCarFenceService.getCarFenceListApi(fenceVo);
    }

    @ApiOperation("添加围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceEditVO", value = "车辆电子围栏编辑VO"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.INSERT)
    @RequestMapping(value = "/add", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarFenceEditVO> add(String token, CarFenceEditVO carFenceEditVO, Integer mapType) {
        TokenUser userToken = getTokenUser();
        RemoteCarFenceEditDto remoteCarFenceEditDto = CarFenceConvertor.INSTANCE.toRemoteCarFenceEditDto(carFenceEditVO);
        remoteCarFenceEditDto.setMapType(mapType);
        remoteCarFenceEditDto.setUser(userToken);
        JsonResult<Long> jsonResult = remoteCarFenceService.addApi(remoteCarFenceEditDto);
        if (JsonResponseUtil.isFail(jsonResult.getRet())) {
            return JsonResponseUtil.fail(jsonResult.getCode(), jsonResult.getTransCode(), jsonResult.getMsg());
        }
        CarFenceEditVO result = new CarFenceEditVO();
        result.setCarFenceId(jsonResult.getData());
        result.setCarNum(null);
        return JsonResponseUtil.succ(result);
    }

    @ApiOperation("修改围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceEditVO", value = "车辆电子围栏编辑VO"),
            @ApiImplicitParam(name = "mapType", value = "地图类型（默认为1） 1：百度坐标系 2：谷歌坐标系")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @RequestMapping(value = "/update", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> update(String token, CarFenceEditVO carFenceEditVO, Integer mapType) {
        TokenUser userToken = getTokenUser();
        RemoteCarFenceEditDto remoteCarFenceEditDto = CarFenceConvertor.INSTANCE.toRemoteCarFenceEditDto(carFenceEditVO);
        remoteCarFenceEditDto.setMapType(mapType);
        remoteCarFenceEditDto.setUser(userToken);
        return remoteCarFenceService.updateApi(remoteCarFenceEditDto);
    }

    /* 删除电子围栏 */
    @ApiOperation("删除围栏")
    @ApiImplicitParam(name = "carFenceId", value = "围栏id")
    @OperationLog(module = BusinessType.FENCE, action = OperationType.DELETE)
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> del(String token, Long carFenceId) {
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        remoteCarFenceService.delApi(carFenceId);
        return JsonResponseUtil.succ();
    }

    /* 根据用户id查询 */
    @ApiOperation("根据用户Id查询围栏")
    @ApiImplicitParam(name = "mapType", value = "地图类型（默认为1） 1：百度坐标系 2：谷歌坐标系", required = false, dataType = "Integer")
    @RequestMapping(value = "/getByUserId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarFence>> getByUserId(String token, Integer mapType) {
        if (mapType == null) {
            mapType = MapConstant.MAP_BAIDU;
        }
        return remoteCarFenceService.getByUserIdForApi(mapType);
    }

    /* 查询电子围栏 */
    @ApiOperation("根据围栏id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carFenceId", value = "围栏Id", required = false, dataType = "Integer"),
            @ApiImplicitParam(name = "mapType", value = "mapType")
    })
    @RequestMapping(value = "/getByCarFenceId",method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<com.swd.ljdw.api.pojo.alarm.RemoteCarFence> getByCarFenceId(String token, Long carFenceId, Integer mapType) {
        return remoteCarFenceService.getByCarFenceIdApi(carFenceId, mapType);
    }
}
