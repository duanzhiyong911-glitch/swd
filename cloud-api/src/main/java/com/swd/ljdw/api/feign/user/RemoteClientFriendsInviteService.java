package com.swd.ljdw.api.feign.user;

import com.swd.ljdw.api.constant.ServiceName;
import com.swd.ljdw.api.pojo.user.friend.RemoteClientFriendsInviteVO;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
@FeignClient(name = ServiceName.USER_SERVICE, path = RemoteClientFriendsInviteService.PATH)
public interface RemoteClientFriendsInviteService {

    String PATH = "/friendsInvite";

    @GetMapping("/countInvitedFriend")
    JsonResult<Long> countInvitedFriend(@RequestParam("startTime") Date startTime, @RequestParam("endTime") Date endTime);

    @GetMapping("/getInvitedFriendUserIds")
    JsonResult<List<Long>> getInvitedFriendUserIds(@RequestParam("startTime") Date startTime, @RequestParam("endTime") Date endTime);

    @GetMapping("/selectBySenderId")
    JsonResult<Long> selectBySenderId(@RequestParam("senderId") Long senderId);

    @GetMapping("/getByUserId")
    JsonResult<RemoteClientFriendsInviteVO> getByUserId(@RequestParam("userId") Long userId);

}
