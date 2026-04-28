package com.swd.ljdw.api.feign.device;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.RemoteCarUserReqDto;
import com.swd.ljdw.api.pojo.device.CarStatusDto;
import com.swd.ljdw.api.pojo.device.api.CarGroupDto;
import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.api.pojo.device.api.*;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.enterprise.EntCountResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.sync.CarJoin;
import com.swd.ljdw.commons.result.BaseResult;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/23 10:55
 * @Since 2023/8/16 11:13
 */
@FeignClient(name = ServiceName.DEVICE_SERVICE, path = RemoteCarGroupService.PATH)
public interface RemoteCarGroupService {

    String PATH = "/carGroup";


    @GetMapping("/getByCarGroupIdApi")
    JsonResult<CarGroupDto> getByCarGroupIdApi(@RequestParam("carGroupId")Long carGroupId);

    /**
     * 根据imei号查询设备信息
     *
     * @param imei imei
     * @return RemoteCarResDto
     */
    @GetMapping(value = "/getByCarGroupId")
    JsonResult<CarGroupDto> getByCarGroupId(@RequestParam("carGroupId") Long carGroupId);
}
