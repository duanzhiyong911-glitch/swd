package com.swd.ljdw.location.controller;

import cn.hutool.core.text.CharSequenceUtil;
import com.swd.ljdw.api.pojo.location.mileage.TodayMileageVo;
import com.swd.ljdw.commons.constant.RedisConstant;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.location.entity.dto.appToClient.res.ToClientCarPosVo;
import com.swd.ljdw.location.entity.dto.appToClient.ToClientUser;
import com.swd.ljdw.location.service.PhonePositionHandlerService;
import com.swd.ljdw.location.service.RedisService;
import com.swd.ljdw.location.service.ToClientPositionService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.TimeUnit;

/**
 * 设备接口
 *
 * @author icxx
 * @version 1.4.0
 * @since 2023 -06-15 14:47:36
 */
@Api(tags = "C端APP-设备监控")
@RestController
@RequestMapping("/device/monitor")
public class DeviceMonitorController extends AbstractController {
    @Autowired
    private RedisService redisService;
    @Autowired
    private ToClientPositionService toClientPositionService;
    @Autowired
    private PhonePositionHandlerService phonePositionHandlerService;


    @ApiOperation("获取设备当天里程")
    @ApiImplicitParams(value = {
            @ApiImplicitParam(name = "deviceId", value = "设备id", dataType = "Long"),
            @ApiImplicitParam(name = "sceneType", value = "应用场景类型，1：手机、2：人员、3：牛羊、4：车载无线、5：车载有线带录音、6：车载有限无录音、7宠物"),
    })
    @GetMapping("getMileage")
    public JsonResult<ToClientCarPosVo> getMileage(Long deviceId, Integer sceneType) {
        ToClientUser user = getToClientUser();
        if (1 != sceneType) {
            Long carId = deviceId;
            return JsonResponseUtil.succ(toClientPositionService.getTotalMileage(carId, user));
        } else {
            String endTime = DateTimeUtil.getUTCNowTime();
            Integer timeZoneSecond = user.getTimeZoneSecond();
            //默认28800
            if(timeZoneSecond==null){
                timeZoneSecond=28800;
            }
            String startTime = DateTimeUtil.getLocalZeroTime(timeZoneSecond);
            //手机设备，获取当天里程
            TodayMileageVo todayMileage = new TodayMileageVo(0);
            String todayMileageKey = RedisConstant.TODAY_MILEAGE_PREFIX + deviceId;
            String val = redisService.get(todayMileageKey);
            if (CharSequenceUtil.isBlank(val)) {
                TodayMileageVo todayMileageVoDb = phonePositionHandlerService.getTodayMileage(deviceId, sceneType, startTime, endTime);
                Integer todayMileageDb = todayMileageVoDb == null ? 0 : todayMileageVoDb.getTodayMileage();
                todayMileage.setTodayMileage(todayMileageDb);
                //过期时间为10分钟
                redisService.setNx(todayMileageKey, todayMileageDb.toString(), 10, TimeUnit.MINUTES);
            } else {
                todayMileage.setTodayMileage(Integer.parseInt(val));
            }
            ToClientCarPosVo toClientCarPosVo = new ToClientCarPosVo();
            //今日里程，手机设备暂不计算总里程
            toClientCarPosVo.setTodayMileages(todayMileage.getTodayMileage());
            return JsonResponseUtil.succ(toClientCarPosVo);
        }
    }
}
