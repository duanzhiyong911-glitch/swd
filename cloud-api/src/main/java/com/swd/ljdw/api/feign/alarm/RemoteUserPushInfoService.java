package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteUserPushInfoService.PATH)
public interface RemoteUserPushInfoService {
    String PATH = "/userPushInfo";

    @GetMapping(value = "/getPushInfo")
    JsonResult<RemoteUserPushInfoVo> getPushInfo(@RequestParam("userType") Integer userType, @RequestParam("userId") Long userId);

    @GetMapping(value = "/getPushInfos")
    JsonResult<List<RemoteUserPushInfoVo>> getPushInfos(@RequestBody List<GetByPushTypeDto> pushTypeDtos);

}
