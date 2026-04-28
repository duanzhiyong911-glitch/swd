package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.alarm.RemoteCarFenceBoundService;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFence;
import com.swd.ljdw.api.pojo.alarm.api.CarFenceVo;
import com.swd.ljdw.api.pojo.alarm.api.GetByUserIdAndCarIdDto;
import com.swd.ljdw.api.pojo.device.CarGroup;
import com.swd.ljdw.api.pojo.device.api.CarDto;
import com.swd.ljdw.api.pojo.device.api.TreeCar;
import com.swd.ljdw.base.core.annotation.OperationLog;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.BusinessType;
import com.swd.ljdw.commons.constant.OperationType;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.controller.AbstractController;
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
 * @author zcone
 */
@RestController
@Slf4j
@Api(value = "开放api车辆围栏绑定接口")
@RequestMapping("openapi/carFenceBound")
public class OpenApiCarFenceBoundController extends AbstractController {

    @Autowired
    private RemoteCarFenceBoundService remoteCarFenceBoundService;

    /* 根据用户id和车辆id查询 */
    @ApiOperation(value = "根据用户id和车辆id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "mapType", value = "地图类型，1：百度地图，2：高德地图"),
            @ApiImplicitParam(name = "carId", value = "车辆id")
    })
    @RequestMapping(value = "/getByUserIdAndCarId",method = {RequestMethod.GET,RequestMethod.POST})
    public JsonResult<List<RemoteCarFence>> getByUserIdAndCarId(String token, @RequestParam(required = false, defaultValue = "1") Integer mapType, Long carId) {
        TokenUser userToken = getTokenUser();
        Assert.notNull(carId,  DetailedErrorType.PARAM_IS_NULL);
        GetByUserIdAndCarIdDto dto = new GetByUserIdAndCarIdDto(userToken, mapType, carId);
        return remoteCarFenceBoundService.getByUserIdAndCarIdApi(dto);
    }

    @ApiOperation("批量绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceIds", value = "电子围栏id,多个逗号分隔", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true, dataType = "Long")
    })
    @RequestMapping(value = "/boundBatchFence", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> boundBatchFence(@RequestParam String token, @RequestParam Long carId, @RequestParam String carFenceIds) {
        return remoteCarFenceBoundService.boundBatchFence(carId, carFenceIds);
    }

    /* 批量解绑 */
    @ApiOperation("批量解除绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceIds", value = "电子围栏id,多个逗号分隔", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true, dataType = "Long")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @RequestMapping(value = "/unBoundBatchFence", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> unBoundBatchFence(String token, Long carId,String carFenceIds) {
        return remoteCarFenceBoundService.unBoundBatchFence(carId, carFenceIds);
    }

    /* 批量绑定 车辆*/
    @ApiOperation("批量绑定车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "围栏Id", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carIds", value = "车辆Id，多车辆用，隔开", required = true, dataType = "String")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @RequestMapping(value = "/boundBatch" , method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> boundBatch(String token, Long carFenceId,String carIds) {
        TokenUser tokenUser = getTokenUser();
        /* 校验 */
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carIds, DetailedErrorType.PARAM_IS_NULL);
        return remoteCarFenceBoundService.boundBatchApi(carFenceId, carIds, tokenUser.getEntId());
    }

    /* 批量解绑 */
    @ApiOperation(value = "批量解绑")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID"),
            @ApiImplicitParam(name = "carIds", value = "车辆ID，多个以逗号分隔")
    })
    @OperationLog(module = BusinessType.FENCE, action = OperationType.UPDATE)
    @RequestMapping(value = "/unBoundBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> unBoundBatch(String token, Long carFenceId,String carIds) {
        /* 校验 */
        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        Assert.hasLength(carIds, DetailedErrorType.PARAM_IS_NULL);

        return remoteCarFenceBoundService.unBoundBatch(carFenceId, carIds);
    }

    @ApiOperation(value = "查询电子围栏绑定车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示记录数"),
            @ApiImplicitParam(name = "pageNO", value = "页码")
    })
    @RequestMapping(value = "/queryCarPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarDto>> queryCarPage(String token,Long carFenceId,
                                                 @RequestParam  (required = false,  defaultValue = "20") Integer rowCount,
                                                 @RequestParam  (required = false, defaultValue = "1") Integer pageNO) {

        Assert.notNull(carFenceId, DetailedErrorType.PARAM_IS_NULL);
        return remoteCarFenceBoundService.queryCarPageApi(carFenceId, rowCount, pageNO);
    }

    /* 分页查询 */
    @ApiOperation("分页查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "userId", value = "用户id"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏id"),
            @ApiImplicitParam(name = "bound", value = "是否绑定"),
            @ApiImplicitParam(name = "rowCount", value = "页面大小 默认20"),
            @ApiImplicitParam(name = "pageNO", value = "页下标 默认1"),
            @ApiImplicitParam(name = "carId", value = "车辆id")
    })
    @RequestMapping(value = "/queryPage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<TreeCar>> queryPage(Long userId, Long carFenceId, Boolean bound,
                                               @RequestParam(required = false,defaultValue = "20") Integer rowCount,
                                               @RequestParam(required = false,defaultValue = "1") Integer pageNO,
                                               Long carId) {
        return remoteCarFenceBoundService.queryPageApi(userId, carFenceId, bound, rowCount, pageNO, carId);
    }

    /* 查询车辆绑定电子围栏 */
    @ApiOperation(value = "查询车辆绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "carId", value = "车辆ID"),
            @ApiImplicitParam(name = "rowCount", value = "每页显示行数"),
            @ApiImplicitParam(name = "pageNO", value = "页数"),
            @ApiImplicitParam(name = "mapType", value = "地图类型")
    })
    @RequestMapping(value = "/queryCarFencePage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<RemoteCarFence>> queryCarFencePage(String token, Long carId,
                                                              @RequestParam(required = false,defaultValue = "20") Integer rowCount,
                                                              @RequestParam(required = false,defaultValue = "1") Integer pageNO,
                                                              @RequestParam(required = false,defaultValue = "1") Integer mapType) {
        Assert.notNull(carId, ErrorTranslateCode.CAR_ID_ISNULL);
        return remoteCarFenceBoundService.queryCarFencePageApi(carId, rowCount, pageNO, mapType);
    }

    /* 根据用户id查询直属车辆 和状态*/
    @ApiOperation("根据用户id查询直属车辆 和状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户id"),
            @ApiImplicitParam(name = "orderType", value = "命令类型"),
            @ApiImplicitParam(name = "groupId", value = "组id"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏id")
    })
    @RequestMapping(value = "/getCarGroupAndStatus",produces = "application/json;charset=UTF-8", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarGroup>> getCarGroupAndStatus(String token, Long targetUserId, Integer orderType,
                                                           @RequestParam(required = false,defaultValue = "0") Long groupId,
                                                           @RequestParam(required = false,defaultValue = "1") Integer mapType,
                                                           Long carFenceId) {
        Assert.notNull(carFenceId, ErrorTranslateCode.PARAMETER_IS_NULL);
        return remoteCarFenceBoundService.getCarGroupAndStatusApi(targetUserId, orderType, groupId, mapType, carFenceId);
    }

    /* 搜索返回最后状态数据 */
    @ApiOperation(value = "搜索返回最后状态数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "token", value = "token"),
            @ApiImplicitParam(name = "targetUserId", value = "目标用户ID"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级"),
            @ApiImplicitParam(name = "name", value = "名称"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID")
    })
    @RequestMapping(value = "/searchCarWithStatus", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<TreeCar>> searchCarWithStatus(String token,
                                                         Long targetUserId,
                                                         @RequestParam(required = false, defaultValue = "false") Boolean recursion,
                                                         String name,
                                                         @RequestParam(required = false,defaultValue = "1") Integer mapType,
                                                         Long carFenceId) {
        Assert.notNull(targetUserId, ErrorTranslateCode.PARAMETER_IS_NULL);
        Assert.hasLength(name, ErrorTranslateCode.PARAMETER_IS_NULL);
        Assert.notNull(carFenceId, ErrorTranslateCode.PARAMETER_IS_NULL);
        return remoteCarFenceBoundService.searchCarWithStatusApi(targetUserId, recursion, name, mapType, carFenceId);
    }

}
