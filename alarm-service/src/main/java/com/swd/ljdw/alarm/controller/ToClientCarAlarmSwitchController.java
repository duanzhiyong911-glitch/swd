package com.swd.ljdw.alarm.controller;

import com.swd.ljdw.alarm.entity.po.ToClientCarAlarmSwitch;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.alarm.service.CarAlarmSwitchService;
import com.swd.ljdw.alarm.util.BeanUtil;
import com.swd.ljdw.api.pojo.alarm.CarAlarmSwitchVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.CarAlarmSwitchConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.pojo.CarAlarmSwitch;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description C端APP-报警设置
 * @Author ldy
 * @Since 2022/11/19 10:34
 */
@Api(tags = "C端APP-报警设置")
@RestController
@RequestMapping("/toClient/carAlarmSwitch")
public class ToClientCarAlarmSwitchController extends AbstractController {

    @Autowired
    private CarAlarmSwitchService carAlarmSwitchService;

    @ApiOperation("获取报警开关状态")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "carId", value = "车辆id", dataType = "long")})
    @GetMapping(value = "/getCarAlarmSwitchInfo")
    public JsonResult<List<ToClientCarAlarmSwitch>> getByCarId(Long carId) {
        ToClientUser user = getToClientUser();
        Assert.notNull(carId, DetailedErrorType.PARAM_IS_NULL);
        List<CarAlarmSwitchVo> carAlarmSwitchs = carAlarmSwitchService.getByCarId(carId);
        return JsonResponseUtil.succ(BeanUtil.copyToList(carAlarmSwitchs, ToClientCarAlarmSwitch.class));
    }


    @ApiOperation("修改报警开关状态")
    @PostMapping(value = "/updateCarAlarmSwitch", produces = MediaType.APPLICATION_JSON_VALUE)
    public JsonResult addOrUpdate(@RequestBody ToClientCarAlarmSwitch carAlarmSwitch) {
        ToClientUser user = getToClientUser();
        /* 校验 */
        Assert.notNull(carAlarmSwitch.getCarId(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carAlarmSwitch.getType(), DetailedErrorType.PARAM_IS_NULL);
        Assert.notNull(carAlarmSwitch.getIsOpen(), DetailedErrorType.PARAM_IS_NULL);

        if (carAlarmSwitch.getType().equals(CarAlarmSwitchConstant.CAR_ALARM_SWITCH_OVERSPEED)) {
            Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
            Integer overSpeedValue = Integer.valueOf(carAlarmSwitch.getValue());
            if (overSpeedValue == null || overSpeedValue <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_STATIC_SPEED_VALVE.intValue() == carAlarmSwitch.getType()) {
            Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
            int staticSpeedValue = Integer.parseInt(carAlarmSwitch.getValue());
            if (staticSpeedValue < 0 || staticSpeedValue > 10) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
        } else if (CarAlarmSwitchConstant.CAR_ALARM_SWITCH_FATIGUE_DRIVING.intValue() == carAlarmSwitch.getType()){
            Assert.hasLength(carAlarmSwitch.getValue(), DetailedErrorType.PARAM_IS_NULL);
            Integer value = Integer.valueOf(carAlarmSwitch.getValue());
            if (value == null || value <= 0) {
                throw new BaseException(DetailedErrorType.PARAM_VALUE_ERROR);
            }
            // 疲劳驾驶时间：小时 -> 秒
            carAlarmSwitch.setValue(String.valueOf(value * 3600));
        }else {
            carAlarmSwitch.setValue("");
        }

        List<Integer> alarmTypes=new ArrayList<>();
        alarmTypes.add(carAlarmSwitch.getType());
        //add by xuejun 无用的代码；涉及相关功能开发，待删除
        if(carAlarmSwitch.getType()==28){
            /**判断是否入围栏告警*/
            alarmTypes.add(17);
            alarmTypes.add(18);
            alarmTypes.add(26);
        }else if(carAlarmSwitch.getType()==29){
            /**判断是否出围栏告警*/
            alarmTypes.add(6);
            alarmTypes.add(9);
            alarmTypes.add(19);
            alarmTypes.add(27);
        }

        for(Integer alarmType:alarmTypes){
            /** 判断是否已经存在 */
            CarAlarmSwitch carAlarmSwitchDB = carAlarmSwitchService.getByCarIdAndType(carAlarmSwitch.getCarId(), alarmType);
            if (carAlarmSwitchDB != null) {
                carAlarmSwitchDB.setIsOpen(carAlarmSwitch.getIsOpen());
                carAlarmSwitchDB.setValue(carAlarmSwitch.getValue());

                carAlarmSwitchService.update(carAlarmSwitchDB);
            } else {
                CarAlarmSwitch copyToEntity = BeanUtil.copyToEntity(carAlarmSwitch, CarAlarmSwitch.class);
                carAlarmSwitchService.insert(copyToEntity);
            }
        }
        return JsonResponseUtil.succ();
    }

}
