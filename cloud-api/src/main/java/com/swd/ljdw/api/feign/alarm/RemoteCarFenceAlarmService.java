package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.*;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmDetailDto;
import com.swd.ljdw.api.pojo.alarm.api.RemoteCarFenceAlarmVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteCarFenceAlarmService.PATH)
public interface RemoteCarFenceAlarmService {

    String PATH = "/carFenceAlarm";

    @PostMapping("/findCarFenceIdByPage")
    JsonResult<List<Long>> findCarFenceIdByPage(@RequestBody RemoteCarFenceIdDto dto);

    @PostMapping("/findFenceAlarmsByPage")
    JsonResult<List<RemoteCarFenceAlarm>> findFenceAlarmsByPage(@RequestBody RemoteFenceAlarmDetailDto dto);

    @PostMapping("/findInOutFenceByPage")
    JsonResult<List<RemoteCarInOutFenceAlarm>> findInOutFenceByPage(@RequestBody InOutFenceAlarmListDto dto);

    @PostMapping("/findInOutFenceByPageAndImeiList")
    JsonResult<List<RemoteCarInOutFenceAlarm>> findInOutFenceByPageAndImeiList(@RequestBody InOutFenceAlarmListDto dto);

    @PostMapping("/findInterval")
    JsonResult<List<RemoteCarInOutFenceAlarm>> findInterval(@RequestBody InOutFenceIntervalDto dto);

    @PostMapping("/fenceAlarmDetailForApi")
    JsonResult<List<RemoteCarFenceAlarmVo>> fenceAlarmDetailForApi(@RequestBody RemoteCarFenceAlarmDetailDto carFenceAlarmDetailDto);
}
