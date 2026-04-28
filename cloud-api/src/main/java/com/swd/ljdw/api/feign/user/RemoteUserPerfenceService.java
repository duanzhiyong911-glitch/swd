package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.pojo.user.userdto.RemoteUserperfenceDto;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "user-service", path = "/perfence")
public interface RemoteUserPerfenceService {

    /**
     * 根据userId perfenceId查询
     *
     * @param fkId
     * @param perfenceId
     * @return
     */
    @GetMapping("queryByUserIdAndPerfenceId")
    JsonResult<RemoteUserperfenceDto> queryByUserIdAndPerfenceId(@RequestParam("fkId") Long fkId,
                                                                 @RequestParam("perfenceId")  Long perfenceId);
    
    @GetMapping("getByUserIdFeign")
    JsonResult<List<RemoteUserperfenceDto>> getByUserIdFeign(@RequestParam("fkId") Long fkId, @RequestParam("fkIdType") Integer fkIdType);

    @GetMapping("/getUserMileagePerfence")
    JsonResult<String> getUserMileagePerfence(@RequestParam("fkId") Long fkId, @RequestParam("fkIdType") Integer fkIdType);

    @GetMapping("/getUserSpeedUnit")
    JsonResult<String> getUserSpeedUnit(@RequestParam("fkId") Long fkId, @RequestParam("fkIdType") Integer fkIdType);

}
