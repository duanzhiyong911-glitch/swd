package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.alarm.EditUserMsgPushDto;
import com.swd.ljdw.api.pojo.alarm.UserDto;
import com.swd.ljdw.api.pojo.alarm.UserIdDto;
import com.swd.ljdw.api.pojo.alarm.UserMsgPushRuleDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/22
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteUserMsgPushRuleService.PATH)
public interface RemoteUserMsgPushRuleService {
    String PATH = "/userMsgPushRule";

    @PostMapping("/addDefaultMsgPush")
    JsonResult<Void> addDefaultMsgPush(@RequestBody UserDto userDto);

    @PostMapping("/editMsgPush")
    JsonResult<Void> editMsgPush(@RequestBody EditUserMsgPushDto editUserMsgPushDto);

    @PostMapping("/deleteMsgPush")
    JsonResult<Void> deleteMsgPush(@RequestBody UserIdDto userIdDto);

    @PostMapping("/getByFkId")
    JsonResult<UserMsgPushRuleDto> getByFkIdAndFkIdType(@RequestParam("fkId") Long fkId, @RequestParam("fkIdType") Integer fkIdType);

    @PostMapping("/getByEmployeeFkIds")
    JsonResult<List<UserMsgPushRuleDto>> getByEmployeeFkIds(@RequestBody UserIdDto userIdDto);

    @GetMapping ("/getUserMsgPush")
    JsonResult<UserMsgPushRuleDto> getUserMsgPush (@RequestParam ("fkId") Long fkId, @RequestParam ("fkIdType") Integer fkIdType);
}
