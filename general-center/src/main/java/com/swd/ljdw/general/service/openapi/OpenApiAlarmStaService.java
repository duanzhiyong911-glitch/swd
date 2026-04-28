package com.swd.ljdw.general.service.openapi;

import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiCarAlarmDTO;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiAlarmGroupByCarVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMachineAlarmVo;

import java.util.List;

/**
 * @Description OpenApiCarService
 * @Author wangyi
 * @Date 2025-02-14
 */
public interface OpenApiAlarmStaService {
    JsonResult<List<OpenApiMachineAlarmVo>> queryDetail(OpenApiCarAlarmDTO carAlarmDTO);
    
    JsonResult<List<OpenApiAlarmGroupByCarVo>> queryGroupByCar(String token, Long userId, String startTime, String endTime, Integer rowCount, Integer pageNO, Integer groupId, TokenUser user);
}
