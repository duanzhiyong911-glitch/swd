package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteClientUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserPhoneDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserTimeDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.ClientUserConvertor;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
import com.swd.ljdw.function.pack.service.feign.ClientUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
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

    @Override
    public List<Long> getUserIdByTime(Date time) {
        RemoteClientUserTimeDto dto = new RemoteClientUserTimeDto(time);
        JsonResult<List<Long>> jsonResult = remoteClientUserService.getUserIdByTime(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(null);
    }

    @Override
    public List<ToClientUser> getListByPhone(List<String> phones) {
        RemoteClientUserPhoneDto dto = new RemoteClientUserPhoneDto(phones);
        JsonResult<List<RemoteClientUserVo>> jsonResult = remoteClientUserService.getListByPhone(dto);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }

}
