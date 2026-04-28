package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.DriverPunchVO;
import com.swd.ljdw.api.pojo.user.driverpunch.RemoteDriverPunchDTO;
import com.swd.ljdw.api.pojo.user.driverpunch.RemoteDriverPunchStaDTO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.general.entity.pojo.RemoteDriverPunchVO;
import com.swd.ljdw.user.entity.pojo.RemoteDriverPunchStaVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteDriverPunchService.PATH)
public interface RemoteDriverPunchService {

    String PATH = "/driverPunch";

    @PostMapping("/punchDetailByCarId")
    JsonResult<List<RemoteDriverPunchVO>> punchDetailByCarId(@RequestBody RemoteDriverPunchDTO dto);

    @PostMapping("/punchStaByCarId")
    JsonResult<List<RemoteDriverPunchStaVO>> punchStaByCarId(@RequestBody RemoteDriverPunchStaDTO dto);

    @GetMapping("/punchDetail")
    JsonResult<List<DriverPunchVO>> punchDetail(@SpringQueryMap DriverPunchDTO dto);



}
