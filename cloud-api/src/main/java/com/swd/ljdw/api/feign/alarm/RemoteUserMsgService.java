package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.AddUserMsgDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

/**
 * @author LSY
 * @since 2023/9/7
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteUserMsgService.PATH)
public interface RemoteUserMsgService {
    String PATH = "/userMsg";

    @PostMapping(value = "/addUserMsg")
    JsonResult<Void> addUserMsg(@RequestBody AddUserMsgDto addUserMsgDto);
}
