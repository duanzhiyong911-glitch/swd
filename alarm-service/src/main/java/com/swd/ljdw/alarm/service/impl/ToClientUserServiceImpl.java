package com.swd.ljdw.alarm.service.impl;

import com.swd.ljdw.alarm.convertor.ClientUserConvertor;
import com.swd.ljdw.alarm.entity.po.ToClientUser;
import com.swd.ljdw.alarm.service.ToClientUserService;
import com.swd.ljdw.api.feign.user.RemoteClientUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.commons.result.JsonResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ToClientUserServiceImpl implements ToClientUserService {

    @Autowired
    private RemoteClientUserService remoteClientUserService;

    @Override
    public ToClientUser getByUserId(Long userId) {
        JsonResult<RemoteClientUserVo> jsonResult = remoteClientUserService.getByUserId(userId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
