package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteClientFriendsInviteService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.ClientFriendsInviteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFriendsInviteServiceImpl implements ClientFriendsInviteService {

    @Autowired
    private RemoteClientFriendsInviteService remoteClientFriendsInviteService;

    @Override
    public Long countInvitedFriend(Date startTime, Date endTime) {
        JsonResult<Long> jsonResult = remoteClientFriendsInviteService.countInvitedFriend(startTime, endTime);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0L);
    }

    @Override
    public List<Long> getInvitedFriendUserIds(Date startTime, Date endTime) {
        JsonResult<List<Long>> jsonResult = remoteClientFriendsInviteService.getInvitedFriendUserIds(startTime, endTime);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public Long selectBySenderId(Long senderId) {
        JsonResult<Long> jsonResult = remoteClientFriendsInviteService.selectBySenderId(senderId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

}
