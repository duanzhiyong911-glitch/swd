package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.punchtimerule.RemotePunchTimeRuleVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemotePunchTimeRuleService.PATH)
public interface RemotePunchTimeRuleService {

    String PATH = "/punchtimerule";

    @GetMapping("/getByImei")
    JsonResult<List<RemotePunchTimeRuleVo>> getByImei(@RequestParam("imei") String imei);

}
