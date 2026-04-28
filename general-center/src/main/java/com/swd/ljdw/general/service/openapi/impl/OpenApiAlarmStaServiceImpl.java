package com.swd.ljdw.general.service.openapi.impl;

import com.swd.ljdw.api.feign.alarm.RemoteAlarmStaService;
import com.swd.ljdw.api.feign.user.RemoteEmployeeService;
import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.alarm.RemoteAlarmGroupByCarVo;
import com.swd.ljdw.api.pojo.alarm.api.CarAlarmDTO;
import com.swd.ljdw.api.pojo.user.employee.EmployeeVo;
import com.swd.ljdw.base.core.exception.BaseException;
import com.swd.ljdw.commons.constant.ResponseCode;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.general.convertor.openapi.OpenApiAlarmStaConvertor;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiCarAlarmDTO;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiAlarmGroupByCarVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMachineAlarmVo;
import com.swd.ljdw.general.entity.pojo.AlarmGroupByCar;
import com.swd.ljdw.general.service.openapi.OpenApiAlarmStaService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * @Description OpenApiAlarmStaServiceImpl
 * @Author wangyi
 * @Date 2025-02-14
 */
@Service
@Slf4j
public class OpenApiAlarmStaServiceImpl implements OpenApiAlarmStaService {
    
    @Autowired
    private RemoteAlarmStaService alarmStaService;

    @Resource
    private RemoteEmployeeService remoteEmployeeService;
    
    @Override
    public JsonResult<List<OpenApiMachineAlarmVo>> queryDetail(OpenApiCarAlarmDTO carAlarmDTO) {
        JsonResult<List<MachineAlarmVo>> result = alarmStaService.queryDetailFeign(carAlarmDTO);
        if (result == null) {
            return JsonResponseUtil.succ();
        }
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        List<OpenApiMachineAlarmVo> openApiMachineAlarmVos = Optional.ofNullable(result.getData())
                .map(OpenApiAlarmStaConvertor.INSTANCE::remoteMachenAlarmToOpenApiVo)
                .orElse(Collections.emptyList());
        return JsonResponseUtil.succ(openApiMachineAlarmVos, result.getTotal());
    }
    
    @Override
    public JsonResult<List<OpenApiAlarmGroupByCarVo>> queryGroupByCar(String token, Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer groupId, TokenUser user) {

        Long entId = null;
        if (Objects.nonNull(userId)) {
            entId = getUserEntId(userId);
            if (Objects.isNull(entId)) {
                return JsonResponseUtil.succ(Collections.emptyList(), 0);
            }
        } else {
            entId = user.getEntId();
        }

        JsonResult<List<RemoteAlarmGroupByCarVo>> result = alarmStaService.queryGroupByCarFeign(entId, startTime, endTime, rowCount, pageNO, groupId == null ? null : groupId.longValue());
        if (result == null) {
            return JsonResponseUtil.succ();
        }
        if (result.getRet().equals(ResponseCode.FAIL)) {
            throw new BaseException(result.getTransCode(), result.getCode(), result.getMsg(), result.getErrData());
        }
        List<OpenApiAlarmGroupByCarVo> openApiAlarmGroupByCarVos = Optional.ofNullable(result.getData())
                .map(OpenApiAlarmStaConvertor.INSTANCE::remoteAlarmGroupByCarToOpenApiVo)
                .orElse(Collections.emptyList());
        return JsonResponseUtil.succ(openApiAlarmGroupByCarVos, result.getTotal());
    }

    private Long getUserEntId (Long userId) {
        // 通过远程服务查询用户对应的企业信息
        EmployeeVo employeeVo = remoteEmployeeService.selectByEmployeeId(userId);
        // 返回查询结果中的企业ID，如果查询结果为空，则返回null
        return Optional.ofNullable(employeeVo).map(EmployeeVo::getEntId).orElse(null);
    }

}
