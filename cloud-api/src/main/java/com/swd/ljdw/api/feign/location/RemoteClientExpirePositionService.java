package com.swd.ljdw.api.feign.location;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.LOCATION_SERVICE, path = RemoteClientExpirePositionService.PATH)
public interface RemoteClientExpirePositionService {

    String PATH = "/expirePosition";

    @PostMapping("/insertExpirePos")
    JsonResult<Void> insertExpirePos(@RequestBody RemoteClientExpirePositionDto remoteClientExpirePositionDto);

    @PostMapping("/deleteExpirePos")
    JsonResult<Void> deleteExpirePos(@RequestBody List<Long> userRelateIds);

    @GetMapping("/getPosition")
    JsonResult<RemoteClientExpirePositionVo> getPosition(@RequestParam("userId") Long userId, @RequestParam("targetUserId") Long targetUserId);

    @GetMapping("/selectByRelateId")
    JsonResult<RemoteClientExpirePositionVo> selectByRelateId(@RequestParam("userRelateId") Long userRelateId);

}
