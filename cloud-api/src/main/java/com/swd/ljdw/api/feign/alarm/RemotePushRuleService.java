package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.GetByPushTypeDto;
import com.swd.ljdw.api.pojo.alarm.PushRuleVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author LSY
 * @since 2023/10/27
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemotePushRuleService.PATH)
public interface RemotePushRuleService {

    String PATH = "/push/rule";

    @PostMapping("/getByPushTypeFeign")
    JsonResult<PushRuleVo> getByPushTypeFeign(@RequestBody GetByPushTypeDto getByPushTypeDto);
}
