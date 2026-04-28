package com.swd.ljdw.user.controller.friend;

import com.swd.ljdw.api.feign.user.RemoteClientFriendService;
import com.swd.ljdw.api.feign.user.RemoteClientFriendsInviteService;
import com.swd.ljdw.api.pojo.user.friend.RemoteClientFriendsInviteVO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.commons.util.JsonResponseUtil;
import com.swd.ljdw.user.controller.AbstractController;
import com.swd.ljdw.user.entity.pojo.phone.ClientFriendsInvite;
import com.swd.ljdw.user.service.friend.ClientFriendsInviteService;
import com.swd.ljdw.user.util.BeanUtil;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
@Api(tags = "C端APP-好友邀请")
@RestController
@RequestMapping(RemoteClientFriendService.PATH)
@SuppressWarnings("AlibabaServiceOrDaoClassShouldEndWithImpl")
public class ClientFriendsInviteController extends AbstractController implements RemoteClientFriendsInviteService {

    @Autowired
    private ClientFriendsInviteService clientFriendsInviteService;

    @Override
    @GetMapping("/countInvitedFriend")
    public JsonResult<Long> countInvitedFriend(@RequestParam("startTime") Date startTime, @RequestParam("endTime") Date endTime) {
        return JsonResponseUtil.succ(clientFriendsInviteService.countInvitedFriend(startTime, endTime));
    }

    @Override
    @GetMapping("/getInvitedFriendUserIds")
    public JsonResult<List<Long>> getInvitedFriendUserIds(@RequestParam("startTime") Date startTime, @RequestParam("endTime") Date endTime) {
        return JsonResponseUtil.succ(clientFriendsInviteService.getInvitedFriendUserIds(startTime, endTime));
    }

    @Override
    @GetMapping("/selectBySenderId")
    public JsonResult<Long> selectBySenderId(@RequestParam("senderId") Long senderId) {
        return JsonResponseUtil.succ(clientFriendsInviteService.selectBysendeeId(senderId));
    }

    @Override
    @GetMapping("/getByUserId")
    public JsonResult<RemoteClientFriendsInviteVO> getByUserId(@RequestParam("userId") Long userId) {
        ClientFriendsInvite clientFriendsInvite = clientFriendsInviteService.getByUserId(userId);
        return JsonResponseUtil.succ(BeanUtil.copyToEntity(clientFriendsInvite, RemoteClientFriendsInviteVO.class));
    }

}
