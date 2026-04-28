package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.alarm.RemoteUserPushInfoService;
import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.UserPushInfoConvertor;
import com.swd.ljdw.user.entity.pojo.UserPushInfo;
import com.swd.ljdw.user.service.UserPushInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class UserPushInfoServiceImpl implements UserPushInfoService {

    @Autowired
    private RemoteUserPushInfoService remoteUserPushInfoService;

    @Override
    public UserPushInfo getPushInfo(Integer userType, Long userId) {
        JsonResult<RemoteUserPushInfoVo> jsonResult = remoteUserPushInfoService.getPushInfo(userType, userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(UserPushInfoConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
