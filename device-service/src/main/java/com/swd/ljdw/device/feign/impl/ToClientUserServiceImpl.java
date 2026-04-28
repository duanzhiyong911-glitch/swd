package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.api.feign.user.RemoteClientUserService;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ClientUserConvertor;
import com.swd.ljdw.device.entity.po.ToClientUser;
import com.swd.ljdw.device.feign.ToClientUserService;
import com.swd.ljdw.device.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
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

    @Override
    public void insert(ToClientUser user) {
        remoteClientUserService.insert(BeanUtil.copyToEntity(user, RemoteClientUserDto.class));
    }

    @Override
    public ToClientUser getByUserName(String userName) {
        JsonResult<RemoteClientUserVo> jsonResult = remoteClientUserService.getByUserName(userName);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

    @Override
    public int updateServiceUserId(ToClientUser user) {
        JsonResult<Integer> jsonResult = remoteClientUserService.updateServiceUserId(BeanUtil.copyToEntity(user, RemoteClientUserDto.class));
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .orElse(0);
    }

    @Override
    public void updateSelective(ToClientUser user) {
        remoteClientUserService.updateSelective(BeanUtil.copyToEntity(user, RemoteClientUserDto.class));
    }

    @Override
    public void registerAfter(Long userId, String userName) {
        remoteClientUserService.registerAfter(userId, userName);
    }

    @Override
    public ToClientUser getUserByPhone(String phone) {
        JsonResult<RemoteClientUserVo> jsonResult = remoteClientUserService.getUserByPhone(phone);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

    @Override
    public List<ToClientUser> selectByUserIds(List<Long> userIds) {
        JsonResult<List<RemoteClientUserVo>> jsonResult = remoteClientUserService.selectByUserIds(userIds);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserConvertor.INSTANCE::remoteVoListToPoList)
                .orElse(null);
    }


}
