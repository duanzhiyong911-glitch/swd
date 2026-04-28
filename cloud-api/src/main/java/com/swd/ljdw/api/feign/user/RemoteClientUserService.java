package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.userdto.*;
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
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteClientUserService.PATH)
public interface RemoteClientUserService {

    String PATH = "/toClient/user";

    /**
     * 根据用户id查询用户信息
     * @param userId 用户id
     * @return RemoteClientUserVo
     */
    @GetMapping("/getByUserId")
    JsonResult<RemoteClientUserVo> getByUserId(@RequestParam("userId") Long userId);

    @PostMapping("/getUserIdByTime")
    JsonResult<List<Long>> getUserIdByTime(@RequestBody RemoteClientUserTimeDto remoteClientUserTimeDto);

    @PostMapping("/getListByPhone")
    JsonResult<List<RemoteClientUserVo>> getListByPhone(@RequestBody RemoteClientUserPhoneDto remoteClientUserPhoneDto);

    @PostMapping("/insert")
    JsonResult<Void> insert(@RequestBody RemoteClientUserDto userDto);

    @GetMapping("/getByUserName")
    JsonResult<RemoteClientUserVo> getByUserName(@RequestParam("userName") String userName);

    @PostMapping("/updateServiceUserId")
    JsonResult<Integer> updateServiceUserId(@RequestBody RemoteClientUserDto userDto);

    @PostMapping("/updateSelective")
    JsonResult<Void> updateSelective(@RequestBody RemoteClientUserDto userDto);

    @PostMapping("/registerAfter")
    JsonResult<Void> registerAfter(@RequestParam("userId") Long userId, @RequestParam("userName") String userName);

    @GetMapping("/getUserByPhone")
    JsonResult<RemoteClientUserVo> getUserByPhone(@RequestParam("phone") String phone);

    @PostMapping("/selectByUserIds")
    JsonResult<List<RemoteClientUserVo>> selectByUserIds(@RequestBody List<Long> userIds);

    @PostMapping("/getPhoneByClientUser")
    JsonResult<List<GetPhoneByClientUserResDto>> getPhoneByClientUser(GetPhoneByClientUserReqDto getPhoneByClientUserReqDto);
}
