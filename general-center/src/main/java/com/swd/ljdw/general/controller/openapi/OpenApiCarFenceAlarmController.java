package com.swd.ljdw.general.controller.openapi;

import com.swd.ljdw.api.feign.alarm.RemoteCarFenceAlarmService;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmVo;
import com.swd.ljdw.commons.result.JsonResult;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author LSY
 * @since 2025/2/17
 */
@RestController
@Slf4j
@Api(value = "开放api车辆围栏告警接口")
@RequestMapping("openapi/carFenceAlarm")
public class OpenApiCarFenceAlarmController {

    @Autowired
    private RemoteCarFenceAlarmService remoteCarFenceAlarmService;

    @ApiOperation(value = "围栏报警详单")
    @PostMapping("/fenceAlarmDetail")
    public JsonResult<List<RemoteCarFenceAlarmVo>> fenceAlarmDetail(@RequestBody RemoteCarFenceAlarmDetailDto carFenceAlarmDetailDto) {
        return remoteCarFenceAlarmService.fenceAlarmDetailForApi(carFenceAlarmDetailDto);
    }
}
