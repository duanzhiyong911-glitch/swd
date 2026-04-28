package com.swd.ljdw.alarm.controller;

import com.alibaba.fastjson.JSONArray;
import com.swd.ljdw.commons.constant.CarAlarmConstant;
import com.swd.ljdw.alarm.convertor.CarAlarmSwitchConvertor;
import com.swd.ljdw.alarm.service.CarAlarmSwitchService;
import com.swd.ljdw.api.feign.alarm.RemoteCarAlarmSwitchService;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import org.apache.commons.lang3.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * @author LSY
 * @since 2023/8/3
 */
@Api(tags = "车辆告警开关")
@RestController
@RequestMapping(RemoteCarAlarmSwitchService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class CarAlarmSwitchController extends AbstractController implements RemoteCarAlarmSwitchService {

    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;

    /**
     * 根据车辆id查询
     * @param carId 车辆id
     * @return 车辆告警开关列表
     */
    @ApiOperation("根据车辆id查询")
    @ApiImplicitParams({
            @ApiImplicitParam(name = "carId", value = "车辆ID")
    })
    @GetMapping(value = "/getByCarId")
    public JsonResult<List<CarAlarmSwitchVo>> getByCarIdByGet(@ApiParam(value = "车辆id", required = true) Long carId) {
        return doGetByCarId(carId);
    }

    /**
     * 根据车辆id查询
     * @param carId 车辆id
     * @return 车辆告警开关列表
     */
    @Override
    @ApiOperation("根据车辆id查询")
    public JsonResult<List<CarAlarmSwitchVo>> getByCarId(@ApiParam(value = "车辆id", required = true) Long carId) {
        return doGetByCarId(carId);
    }

    @NotNull
    private JsonResult<List<CarAlarmSwitchVo>> doGetByCarId(Long carId) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);

        List<CarAlarmSwitchVo> carAlarmSwitchList = carAlarmSwitchService.getByCarId(carId);
        return JsonResponseUtil.succ(carAlarmSwitchList);
    }

    /**
     * 增改车辆警告开关
     * @param carAlarmSwitchDto 车辆警告开关
     * @return 增改结果
     */
    @ApiOperation("增改车辆警告开关")
    @RequestMapping(value = "/addOrUpdate", method = {RequestMethod.GET, RequestMethod.POST})
    public JsonResult<Void> addOrUpdate(@ApiParam(value = "车辆平台告警开关", required = true) @RequestBody CarAlarmSwitchDto carAlarmSwitchDto) {
        TokenUser user = getTokenUser();
        carAlarmSwitchService.insertOrUpdate(carAlarmSwitchDto, user.getLang());
        return JsonResponseUtil.succ();
    }


    /**
     * 根据车辆id查询
     * @param carId 车辆id
     * @return 车辆告警开关列表
     */
    @Override
    @ApiOperation("根据车辆id查询")
    public JsonResult<CarAlarmSwitchVo> getByCarIdAndType(@ApiParam(value = "车辆id", required = true) @RequestParam("carId") Long carId,
                                                          @ApiParam(value = "告警类型", required = true) @RequestParam("type")  Integer type) {
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(type, DetailedErrorType.PARAM_IS_NULL);

        CarAlarmSwitch carAlarmSwitch = carAlarmSwitchService.getByCarIdAndType(carId, type);
        return JsonResponseUtil.succ(CarAlarmSwitchConvertor.INSTANCE.toVo(carAlarmSwitch));
    }

    @Override
    @ApiOperation("修改车辆告警开关")
    public JsonResult<Void> edit(@ApiParam(value = "车辆告警开关", required = true) @RequestBody CarAlarmSwitchDto carAlarmSwitchDto) {
        carAlarmSwitchService.edit(carAlarmSwitchDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("批量修改车辆告警开关")
    public JsonResult<Void> editBatch(@ApiParam(value = "车辆告警开关", required = true) @RequestBody CarAlarmSwitchEditBatchDto carAlarmSwitchEditBatchDto) {
        carAlarmSwitchService.editBatch(carAlarmSwitchEditBatchDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("维护用-批量修改车辆告警开关")
    public JsonResult<Void> editBatchByCarIds(@ApiParam(value = "车辆告警开关", required = true) @RequestBody CarAlarmSwitchEditBatchByCarIdsDto carAlarmSwitchEditBatchByCarIdsDto) {
        carAlarmSwitchService.editBatchByCarIds(carAlarmSwitchEditBatchByCarIdsDto);
        return JsonResponseUtil.succ();
    }

    @Override
    @ApiOperation("根据车辆id集合和告警类型批量查询车辆告警开关")
    public JsonResult<List<CarAlarmSwitchVo>> getByTypeAndCarIds(@RequestBody GetByTypeAndCarIdsDto getByTypeAndCarIdsDto) {
        List<Long> carIds = getByTypeAndCarIdsDto.getCarIds();
        Assert.notEmptyCollect(carIds, DetailedErrorType.PARAM_IS_NULL);
        Integer type = getByTypeAndCarIdsDto.getType();
        Assert.notNull(type, DetailedErrorType.PARAM_IS_NULL);

        List<CarAlarmSwitchVo> carAlarmSwitchVoList = carAlarmSwitchService.getByTypeAndCarIds(carIds, type);
        return JsonResponseUtil.succ(carAlarmSwitchVoList);
    }

    @Override
    @ApiOperation("根据车辆id查询")
    public JsonResult<List<CarAlarmSwitchVo>> getByCarIdV2(Long carId) {
        return this.doGetByCarId(carId);
    }

    @Override
    public JsonResult<Void> editApi(Long carId, Boolean overSpeedSwitch, Double overSpeedValue, String carAlarmSwitchesStr) {
        List<CarAlarmSwitchDto> carAlarmSwitchList = new ArrayList<>(0);
        if (StringUtils.isNotBlank(carAlarmSwitchesStr)) {
            carAlarmSwitchList = JSONArray.parseArray(carAlarmSwitchesStr, CarAlarmSwitchDto.class);
            for (CarAlarmSwitchDto carAlarmSwitch : carAlarmSwitchList) {
                Assert.notNull(carAlarmSwitch.getType(), DetailedErrorType.PARAM_IS_NULL);
                Assert.notNull(carAlarmSwitch.getIsOpen(), DetailedErrorType.PARAM_IS_NULL);
                carAlarmSwitch.setCarId(carId);

                if (Objects.equals(carAlarmSwitch.getType(), CarAlarmConstant.CAR_ALARM_PUSH_OVERSPEED)) {
                    Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
                    Double overSpeed = Double.valueOf(carAlarmSwitch.getValue());
                    if (overSpeed == null || overSpeed.compareTo(0.0) <= 0) {
                        throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
                    }
                } else {
                    carAlarmSwitch.setValue("");
                }
            }
        }

        // APP端的车辆信息修改不涉及车辆告警开关
        if (overSpeedSwitch != null && overSpeedValue != null) {
            CarAlarmSwitchDto carAlarmSwitch = new CarAlarmSwitchDto();
            carAlarmSwitch.setCarId(carId);
            carAlarmSwitch.setIsOpen(overSpeedSwitch);
            carAlarmSwitch.setType(CarAlarmConstant.CAR_ALARM_PUSH_OVERSPEED);
            carAlarmSwitch.setValue(String.valueOf(overSpeedValue));
            carAlarmSwitchService.edit(carAlarmSwitch);
        }

        // modify by xuejun on 2019-07-30
        if (StringUtils.isNotBlank(carAlarmSwitchesStr)) {
            carAlarmSwitchService.editBatch(new CarAlarmSwitchEditBatchDto(carId, carAlarmSwitchList));
        }
        return JsonResponseUtil.succ();
    }



    @GetMapping("/modifyDriverSwitch")
    public JsonResult modifyDriverSwitch(@RequestParam("carId") Long carId){

        carAlarmSwitchService.modifyDriverSwitch(carId);
        return JsonResponseUtil.succ("修改成功");
    }
}
