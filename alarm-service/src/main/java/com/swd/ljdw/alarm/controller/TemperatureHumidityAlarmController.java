package com.swd.ljdw.alarm.controller;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.swd.ljdw.alarm.entity.dto.req.LabelAlarmSwitchDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDetailDto;
import com.swd.ljdw.alarm.entity.dto.req.TempHumidAlarmDto;
import com.swd.ljdw.alarm.entity.dto.res.CarTempHumidAlarmDetail;
import com.swd.ljdw.alarm.entity.dto.res.TempHumidAlarmVo;
import com.swd.ljdw.alarm.entity.po.LabelAlarmSwitch;
import com.swd.ljdw.alarm.feign.CarService;
import com.swd.ljdw.alarm.service.AuthService;
import com.swd.ljdw.alarm.service.LabelAlarmSwitchService;
import com.swd.ljdw.alarm.service.TemperatureHumidityAlarmService;
import com.swd.ljdw.api.feign.alarm.RemoteTemperatureHumidityAlarmService;
import com.swd.ljdw.api.feign.device.RemoteCarFunctionService;
import com.swd.ljdw.api.feign.user.RemoteUserService;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmDetailReqDto;
import com.swd.ljdw.api.pojo.alarm.RemoteCarTempHumidAlarmDetailDto;
import com.swd.ljdw.base.core.annotation.CommonRepeatRequestChecker;
import com.swd.ljdw.base.core.annotation.FunctionVersionCheck;
import com.swd.ljdw.base.core.constant.ColumnKeyType;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.base.core.util.Assert;
import com.swd.ljdw.commons.constant.MapConstant;
import com.swd.ljdw.commons.constant.SaasFunctionIdConstant;
import com.swd.ljdw.commons.constant.UserConstant;
import com.swd.ljdw.commons.enums.DetailedErrorType;
import com.swd.ljdw.commons.enums.ErrorTranslateCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.DateTimeUtil;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import io.swagger.annotations.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * @Description LabelController
 * @Author wangyi
 * @Date 2024-07-29
 */

@Api(tags = "温湿度报警")
@RestController
@RequestMapping(RemoteTemperatureHumidityAlarmService.PATH)
public class TemperatureHumidityAlarmController extends AbstractController implements RemoteTemperatureHumidityAlarmService {

    @Autowired
    private TemperatureHumidityAlarmService temperatureHumidityAlarmService;

    @Override
    public JsonResult<List<RemoteCarTempHumidAlarmDetailDto>> queryAlarmDetail(RemoteAlarmDetailReqDto carAlarmDTO) {
        TempHumidAlarmDetailDto alarmDetailDto = BeanUtil.copyProperties(carAlarmDTO, TempHumidAlarmDetailDto.class);
        List<CarTempHumidAlarmDetail> alarmDetails = temperatureHumidityAlarmService.queryAlarmDetail(alarmDetailDto, carAlarmDTO.getAddressParsePlatform()).getData();
        return JsonResponseUtil.succ(BeanUtil.copyToList(alarmDetails, RemoteCarTempHumidAlarmDetailDto.class));
    }
}
