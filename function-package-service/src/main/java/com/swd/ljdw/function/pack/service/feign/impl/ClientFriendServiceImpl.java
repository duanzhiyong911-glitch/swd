package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteClientFriendService;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.service.feign.ClientFriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientFriendServiceImpl implements ClientFriendService {

    @Autowired
    private RemoteClientFriendService remoteClientFriendService;

    @Override
    public Long getInitiativeRelateFriends(Long userId) {
        JsonResult<Long> jsonResult = remoteClientFriendService.getInitiativeRelateFriends(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0L);
    }

    @Override
    public Long getTotalRelateCount(Long userId) {
        JsonResult<Long> jsonResult = remoteClientFriendService.getTotalRelateCount(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0L);
    }

    @Override
    public Long countValidFriends(Long userId) {
        JsonResult<Long> jsonResult = remoteClientFriendService.countValidFriends(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0L);
    }

    @Override
    public Long countFailureFriends(Long userId) {
        JsonResult<Long> jsonResult = remoteClientFriendService.countFailureFriends(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0L);
    }

}
