package com.swd.ljdw.api.feign.general;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.general.LoginLogVo;
import com.swd.ljdw.api.pojo.general.RemoteLoginLogDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/29
 */
@FeignClient(name = ServiceName.GENERAL_SERVICE, path = RemoteLoginLogService.PATH)
public interface RemoteLoginLogService {
    String PATH = "/loginLog";

    @GetMapping("/queryPage")
    JsonResult<List<LoginLogVo>> queryPage(@RequestParam("name") String name, @RequestParam("startTime") String startTime, @RequestParam("endTime") String endTime,
                                           @RequestParam("rowCount") Integer rowCount, @RequestParam("pageNO") Integer pageNO);

    @GetMapping("/queryByLoginTime")
    JsonResult<List<RemoteLoginLogDto>> queryByLoginTime(@RequestParam("loginTime") String loginTime);
}
