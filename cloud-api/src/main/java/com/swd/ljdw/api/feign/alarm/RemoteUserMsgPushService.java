package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.RemoteAisimApiResDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/11
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteUserMsgPushService.PATH)
public interface RemoteUserMsgPushService {
    String PATH = "/userMsgPush";

    @GetMapping("/getAisimApiEntIdList")
    JsonResult<List<Long>> getAisimApiEntIdList();

    @GetMapping("/getByEntId")
    JsonResult<List<RemoteAisimApiResDto>> getByEntId(@RequestParam("entId") Long entId);
}
