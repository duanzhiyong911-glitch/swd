package com.swd.ljdw.alarm.controller.fleet;


import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.google.common.collect.Lists;
import com.swd.ljdw.alarm.controller.AbstractController;
import com.swd.ljdw.alarm.entity.dto.mid.CarFenceSta;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceDto;
import com.swd.ljdw.alarm.entity.dto.req.CarFenceEditDto;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceEditVo;
import com.swd.ljdw.alarm.entity.dto.res.CarFenceVo;
import com.swd.ljdw.alarm.entity.po.CarFence;
import com.swd.ljdw.alarm.feign.UserService;
import com.swd.ljdw.alarm.service.CarFenceBoundService;
import com.swd.ljdw.alarm.service.CarFenceService;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.ObjectDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.commons.util.UserUtils;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

/**
 * @author 李渡昌
 */
@Api(tags = "车队1.0 围栏")
@RestController
@RequestMapping("/fleet/carFence")
public class FleetCarFenceController extends AbstractController {
    @Autowired
    private CarFenceService carFenceService;
    @Autowired
    private UserService userService;
    @Autowired
    private CarFenceBoundService carFenceBoundService;

    /***
     * 根据用户id分页查询， APP也用到，做一个版本控制
     * @return
     */
    @ApiOperation("根据用户id分页查询")
    @ApiImplicitParam(name = "fenceVo", value = "电子围栏")
    @RequestMapping(value = "/getByObjectTypePage", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult getByObjectTypePage(CarFenceDto fenceVo) {
        TokenUser user = getTokenUser();
        if (Objects.isNull(fenceVo.getObjectId())||Objects.isNull(fenceVo.getObjectType())){
            ObjectDto objectDto = UserUtils.getObjectDto(user);
            fenceVo.setObjectId(objectDto.getObjectId());
            fenceVo.setObjectType(objectDto.getObjectType());
        }
        fenceVo.setUserType(user.getUserType());
        // 单个接口做版本控制，不影响其他接口
//        if (StringUtils.isNotBlank(fenceVo.getVersion())) {
//            fenceVo.setTypes(null);
//        } else {
//            //兼容 APP 2.2.0之前版本
//            List<Integer> types = new ArrayList<>();
//            types.add(0);
//            types.add(1);
//            fenceVo.setTypes(types);
//        }
        IPage<CarFenceVo> carFenceList = carFenceService.getCarFenceList(fenceVo);
        return JsonResponseUtil.succ(carFenceList.getRecords(), (int) carFenceList.getTotal());
    }

    @ApiOperation("修改围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceEditDto", value = "车辆电子围栏编辑VO"),
            @ApiImplicitParam(name = "mapType", value = "地图类型（默认为1） 1：百度坐标系 2：谷歌坐标系")
    })
    @PostMapping(value = "/update")
    public JsonResult<Void> update(@RequestBody CarFenceEditDto carFenceEditDto) {
        TokenUser userToken = getTokenUser();
        CarFence carFence = BeanUtil.copyProperties(carFenceEditDto, CarFence.class);
        // 体验用户判断 todo
        if (userService.demoCheck(userToken.getUserId())){
            throw new BaseException(DetailedErrorType.NO_OPERATING_PERMISSION);
        }
        if (carFenceEditDto.getMapType() == null) {
            carFenceEditDto.setMapType(MapConstant.MAP_BAIDU);
        }
        carFenceService.update(userToken, carFence, carFenceEditDto.getMapType(), userToken.getLang());
        return JsonResponseUtil.succ();
    }

    @ApiOperation("删除围栏")
    @ApiImplicitParam(name = "carFenceId", value = "围栏id")
    @RequestMapping(value = "/del", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> del(Long carFenceId) {
        carFenceService.delAndSyn(carFenceId);
        return JsonResponseUtil.succ();
    }

    @ApiOperation(value = "批量删除围栏")
    @ApiImplicitParam(name = "carFenceIds",value = "电子围栏id")
    @PostMapping(value = "/delBatch")
    public JsonResult<Void> delBatch(@RequestParam String carFenceIds) {
        List<String> idList = new ArrayList<>(Arrays.asList(carFenceIds.split(",")));
        for (String string : idList) {
            carFenceService.delAndSyn(Long.parseLong(string));
        }
        return JsonResponseUtil.succ();
    }

    @ApiOperation("批量转移围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "targetDeptId", value = "转移的目标部门id", required = true),
            @ApiImplicitParam(name = "objectType", value = "对象类型", required = true),
            @ApiImplicitParam(name = "carfenceIds", value = "需要转移的围栏列表", required = true)
    })
    @PostMapping(value = "/batchTransfer")
    public JsonResult<Void> batchTransfer(@RequestParam Long targetObjectId, @RequestParam Integer objectType,@RequestParam String carfenceIds) {
        carFenceService.batchTransfer(targetObjectId, objectType, carfenceIds);
        return JsonResponseUtil.succ();

    }

    @ApiOperation("根据围栏id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceId", value = "围栏Id", required = true, dataType = "Long"),
            @ApiImplicitParam(name = "mapType", value = "地图类型", required = false, dataType = "Integer")
    })
    @RequestMapping(value = "/getByCarFenceId", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<CarFence> getByCarFenceId(@RequestParam Long carFenceId, @RequestParam(defaultValue = "1", required = false) Integer mapType) {
        TokenUser userToken = getTokenUser();
        CarFence carFence = carFenceService.getByIdAndMapType(carFenceId, mapType);
        if (carFence != null) {
            String customName = UserUtils.singleDevice(userToken)?
                    userToken.getUserName():
                    userService.getByDeptId(userToken.getDeptId()).getDeptName();
            //查询绑定设备数量
            List<CarFenceSta> carFenceStaes = carFenceBoundService.groupByCarFenceId(Lists.newArrayList(carFenceId));
            carFence.setCarNum(CollectionUtils.isNotEmpty(carFenceStaes)?carFenceStaes.get(0).getCarNum():0);
            carFence.setCustomName(customName);
        }
        return JsonResponseUtil.succ(carFence);
    }

    @ApiOperation("添加围栏")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carFenceEditDto", value = "车辆电子围栏编辑Dto"),
    })
    @PostMapping(value = "/add")
    public JsonResult<CarFenceEditVo> add(@RequestBody CarFenceEditDto carFenceEditDto) {
        TokenUser userToken = getTokenUser();
        return JsonResponseUtil.succ(carFenceService.add(carFenceEditDto, userToken));
    }

}
