package com.swd.ljdw.alarm.controller.fleet;

import com.swd.ljdw.alarm.controller.AbstractController;
import com.swd.ljdw.alarm.entity.dto.req.GroupFenceBoundDto;
import com.swd.ljdw.alarm.entity.dto.res.CarGroupVo;
import com.swd.ljdw.alarm.entity.dto.res.GroupFenceBoundVo;
import com.swd.ljdw.alarm.entity.dto.res.TreeCarVo;
import com.swd.ljdw.alarm.service.*;
import com.swd.ljdw.alarm.util.StringUtil;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Api(tags = "车队版电子围栏绑定")
@RestController
@RequestMapping("/fleet/carFenceBound")
public class FleetCarFenceBoundController extends AbstractController {

    @Autowired
    private CarFenceBoundService carFenceBoundService;

    @ApiOperation("批量绑定车辆")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "围栏Id", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carIds", value = "车辆Id，多车辆用，隔开", required = true, dataType = "String")
    })
    @RequestMapping(value = "/boundBatch" , method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> boundBatch(@RequestParam Long carFenceId,@RequestParam String carIds) {
        carFenceBoundService.boundBatch(carFenceId, carIds);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "批量解绑")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID"),
            @ApiImplicitParam(name = "carIds", value = "车辆ID，多个以逗号分隔")
    })
    @RequestMapping(value = "/unBoundBatch", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> unBoundBatch(@RequestParam Long carFenceId,@RequestParam String carIds) {
        List<Long> carIdList= StringUtil.getLongList(carIds);
        carFenceBoundService.delAndSynForCarBatch(carFenceId, carIdList);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量解除绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceIds", value = "电子围栏id,多个逗号分隔", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true, dataType = "Long")
    })
    @RequestMapping(value = "/unBoundBatchFence", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> unBoundBatchFence(@RequestParam Long carId,@RequestParam String carFenceIds) {
        List<Long> carFenceIdList=StringUtil.getLongList(carFenceIds);
        carFenceBoundService.delBatchAndSyn(carId, carFenceIdList);
        return JsonResponseUtil.succ();
    }

    @ApiOperation("根据类型查询直属车辆和状态")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "objectId", value = "对象ID 组织/部门/个人的ID"),
            @ApiImplicitParam(name = "objectType", value = "对象类型，1：组织 2：部门 3：个人"),
            @ApiImplicitParam(name = "orderType", value = "命令类型"),
            @ApiImplicitParam(name = "groupId", value = "组id"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏id", required = true)
    })
    @RequestMapping(value = "V2/getCarGroupAndStatus",produces = "application/json;charset=UTF-8", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<CarGroupVo>> getCarGroupAndStatusByObjectType(Long objectId, Integer objectType, Integer orderType,
                                                                         @RequestParam(defaultValue = "0", required = false) Long groupId,
                                                                         @RequestParam(defaultValue = "1", required = false) Integer mapType,
                                                                         @RequestParam Long carFenceId) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carFenceBoundService.getCarGroupAndStatusByObjectType(
                objectId, objectType, orderType, groupId, mapType, carFenceId, userToken));
    }

    /**
     * 获取绑定围栏的用户-车辆分组
     * <br/> 默认取第一个分组前20个数据
     * @Date: 2021/2/20  11:00
     */
    @ApiOperation("获取围栏关联的车辆分组数据 APP")
    @GetMapping("/getBoundGroup")
    public JsonResult<List<GroupFenceBoundVo>> getBoundGroup(GroupFenceBoundDto req) {
        TokenUser user = getTokenUser();
        return JsonResponseUtil.succ(carFenceBoundService.getBoundGroup(req, user));
    }

    @ApiOperation(value = "搜索返回最后状态数据")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "entId", value = "目标组织ID"),
            @ApiImplicitParam(name = "recursion", value = "是否包含下级"),
            @ApiImplicitParam(name = "name", value = "名称"),
            @ApiImplicitParam(name = "mapType", value = "地图类型"),
            @ApiImplicitParam(name = "carFenceId", value = "电子围栏ID")
    })
    @RequestMapping(value = "/searchCarWithStatus", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<List<TreeCarVo>> searchCarWithStatus(Long entId, @RequestParam(defaultValue = "false", required = false) Boolean recursion,
                                                           String name, @RequestParam(defaultValue = "1", required = false) Integer mapType, Long carFenceId) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carFenceBoundService.searchCarWithStatus(entId, recursion, name, mapType, carFenceId, userToken));
    }

    @ApiOperation("批量绑定电子围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceIds", value = "电子围栏id,多个逗号分隔", required = true, dataType = "Integer"),
            @ApiImplicitParam(name = "carId", value = "车辆Id", required = true, dataType = "Long")
    })
    @RequestMapping(value = "/boundBatchFence", method = {RequestMethod.GET, RequestMethod.POST})
    @FunctionVersionCheck(functionId = 1001L, columnKey = "carId", columnKeyType = ColumnKeyType.CARID)
    public JsonResult<Void> boundBatchFence(@RequestParam Long carId,@RequestParam String carFenceIds) {
        TokenUser user = getTokenUser();
        List<Long> carFenceIdArray = StringUtil.getLongList(carFenceIds);
        carFenceBoundService.boundBatchFence(carId, carFenceIdArray);
        return JsonResponseUtil.succ();
    }

}
