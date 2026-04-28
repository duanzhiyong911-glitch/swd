package com.swd.ljdw.user.service.impl;

import com.swd.ljdw.api.feign.location.RemoteClientExpirePositionService;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.user.convertor.ClientExpirePositionConvertor;
import com.swd.ljdw.user.entity.pojo.phone.ClientExpirePosition;
import com.swd.ljdw.user.service.ClientExpirePositionService;
import com.swd.ljdw.user.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientExpirePositionServiceImpl implements ClientExpirePositionService {

    @Autowired
    private RemoteClientExpirePositionService remoteClientExpirePositionService;

    @Override
    public void insert(ClientExpirePosition clientExpirePosition) {
        remoteClientExpirePositionService.insertExpirePos(BeanUtil.copyToEntity(clientExpirePosition, RemoteClientExpirePositionDto.class));
    }

    @Override
    public void delete(List<Long> userRelateIds) {
        remoteClientExpirePositionService.deleteExpirePos(userRelateIds);
    }

    @Override
    public ClientExpirePosition getPosition(Long userId, Long targetUserId) {
        JsonResult<RemoteClientExpirePositionVo> jsonResult = remoteClientExpirePositionService.getPosition(userId, targetUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientExpirePositionConvertor.INSTANCE::remoteVoToPo)
                .orElse(null);
    }

}
