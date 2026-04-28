package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListDto;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteRelateIdListVo;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteUserIdListDto;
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
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteClientUserRelateService.PATH)
public interface RemoteClientUserRelateService {

    String PATH = "/toClient/userRelate";

    @GetMapping("/selectByCarId")
    JsonResult<RemoteClientUserRelateVo> selectByCarId(@RequestParam("carId") Long carId);

    @GetMapping("/selectUserIdByDeviceId")
    JsonResult<RemoteClientUserRelateVo> selectUserIdByDeviceId(@RequestParam("deviceId") Long deviceId);

    @GetMapping("/selectAllRelateIdByUserId")
    JsonResult<RemoteRelateIdListVo> selectAllRelateIdByUserId(@RequestParam("userId") Long userId);

    @PostMapping("/updateEffectiveness")
    JsonResult<Integer> updateEffectiveness(@RequestBody RemoteRelateIdListDto remoteRelateIdListDto);

    @GetMapping("/selectByUserIdAndTargetUserId")
    JsonResult<RemoteClientUserRelateVo> selectByUserIdAndTargetUserId(@RequestParam("userId") Long userId, @RequestParam("targetUserId") Long targetUserId);

    @PostMapping("/selectFriendRelate")
    JsonResult<List<RemoteClientUserRelateVo>> selectFriendRelate(@RequestBody RemoteUserIdListDto remoteUserIdListDto);

    @GetMapping("/getEffectiveRelate")
    JsonResult<List<RemoteClientUserRelateVo>> getEffectiveRelate();

    @GetMapping("/getByUserId")
    JsonResult<List<RemoteClientUserRelateVo>> getByUserId(@RequestParam("userId") Long userId);

    @GetMapping("/selectByUserIdAndDeviceId")
    JsonResult<RemoteClientUserRelateVo> selectByUserIdAndDeviceId(@RequestParam("userId") Long userId, @RequestParam("deviceId") Long deviceId);

}
