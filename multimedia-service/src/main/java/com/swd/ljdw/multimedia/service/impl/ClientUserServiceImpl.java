package com.swd.ljdw.multimedia.service.impl;

import com.swd.ljdw.api.feign.user.RemoteClientUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.multimedia.convertor.ClientUserConvertor;
import com.swd.ljdw.multimedia.entity.pojo.ToClientUser;
import com.swd.ljdw.multimedia.service.ClientUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientUserServiceImpl implements ClientUserService {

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
