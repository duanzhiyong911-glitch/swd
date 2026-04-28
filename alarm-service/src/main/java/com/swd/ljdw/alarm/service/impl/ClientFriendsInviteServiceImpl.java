package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.convertor.ClientFriendsInviteConvertor;
import com.swd.ljdw.alarm.entity.dto.mid.ClientFriendsInvite;
import com.swd.ljdw.alarm.service.ClientFriendsInviteService;
import com.swd.ljdw.api.feign.user.RemoteClientFriendsInviteService;
import com.swd.ljdw.api.pojo.user.friend.RemoteClientFriendsInviteVO;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFriendsInviteServiceImpl implements ClientFriendsInviteService {

    @Autowired
    private RemoteClientFriendsInviteService remoteClientFriendsInviteService;

    @Override
    public ClientFriendsInvite getByUserId(Long userId) {
        JsonResult<RemoteClientFriendsInviteVO> jsonResult = remoteClientFriendsInviteService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientFriendsInviteConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
