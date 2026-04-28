package com.swd.ljdw.device.controller;

import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.device.entity.pojo.rollCall.*;
import com.swd.ljdw.device.service.AuthService;
import com.swd.ljdw.device.service.RollCallCommandService;
import com.swd.ljdw.device.util.BeanUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@Api(tags = "点名模块接口")
@RestController
@RequiredArgsConstructor
@RequestMapping("/rollCall")
public class RollCallCommandController extends AbstractController {

    private final RollCallCommandService rollCallCommandService;

    @Autowired
    private AuthService authService;

    @ApiOperation(value = "追踪-点名逻辑")
    @GetMapping(value = "/pointName")
    public JsonResult<Void> pointName(@RequestParam Long carId, @RequestParam Boolean isFirstRequest) {
        TokenUser tokenUser = getTokenUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        authService.checkDeviceAuth(tokenUser, carId);
        rollCallCommandService.pointNameCommandHandler(carId, tokenUser, isFirstRequest);
        return JsonResponseUtil.succ();
    }


    @ApiOperation(value = "定位监控-点名模块分组查询")
    @PostMapping(value = "/getRollCallGroups")
    public JsonResult<List<RollCallCarGroupVo>> getRollCallGroups(@RequestBody RollCallGroupDto rollCallGroupDto) {
        TokenUser tokenUser = getTokenUser();
        List<RollCallCarGroupVo> rollCallCarGroupVos = rollCallCommandService.getRollCallGroups(rollCallGroupDto, tokenUser);
        return JsonResponseUtil.succ(rollCallCarGroupVos);
    }


    @ApiOperation(value = "定位监控-点名模块根据设备分组id查询分组下的设备信息")
    @PostMapping(value = "/getRollCallCars")
    public JsonResult<List<RollCallGroupVo>> getRollCallCars(@RequestBody RollCallCarsDto rollCallCarsDto) {
        TokenUser tokenUser = getTokenUser();
        List<RollCallGroupVo> monitorGroupVoList = rollCallCommandService.getRollCallCars(BeanUtil.copyToEntity(rollCallCarsDto, RollCallCarsDto.class), tokenUser);
        return JsonResponseUtil.succ(monitorGroupVoList);
    }


    @ApiOperation(value = "定位监控-点名模块根据设备分组id查询分组下的设备信息")
    @PostMapping(value = "/rollCallBatch")
    public JsonResult<RollCallBatchVo> rollCallBatch(@RequestBody RollCallBatchDto rollCallBatchDto) {
        TokenUser tokenUser = getTokenUser();
        RollCallBatchVo monitorGroupVoList = rollCallCommandService.rollCallBatch(rollCallBatchDto, tokenUser);
        return JsonResponseUtil.succ(monitorGroupVoList);
    }
}
