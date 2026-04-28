package com.swd.ljdw.api.feign.alarm;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.userdto.RemoteFkIdResDto;
import com.swd.ljdw.commons.pojo.AppPush;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2023/10/31
 */
@FeignClient(name = ServiceName.ALARM_SERVICE, path = RemoteAppPushService.PATH)
public interface RemoteAppPushService {

    String PATH = "/appPush";

    @GetMapping("/invalidBound")
    JsonResult<Void> invalidBound(@RequestParam("clientId") String clientId);

    @PostMapping("/delByIdAndType")
    JsonResult<Void> delByIdAndType(@RequestParam("id") Long id, @RequestParam("type") Integer type);

    @PostMapping("/getBatchByStartId")
    JsonResult<List<AppPush>> getBatchByStartId(@RequestParam("id") Long id);

    @PostMapping("/getByFkIdDtos")
    JsonResult<List<AppPush>> getByFkIdDtos(@RequestBody List<RemoteFkIdResDto> fkIdDtos);

    /**
     * 失效绑定关系
     * @param clientId  设备标识
     * @param fkIdType 关联类型
     * @param fkId 关联id
     * @return 0失效失败，1失效成功
     */
    @PostMapping("/invalidBoundByParams")
    JsonResult<Void> invalidBoundByParams (@RequestParam("clientId") String clientId, @RequestParam("fkIdType") Integer fkIdType, @RequestParam("fkId") Long fkId);
}
