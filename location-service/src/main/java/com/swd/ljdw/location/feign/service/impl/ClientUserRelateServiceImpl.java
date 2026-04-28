package com.swd.ljdw.location.feign.service.impl;

import com.swd.ljdw.api.feign.user.RemoteClientUserRelateService;
import com.swd.ljdw.api.pojo.user.userRelate.RemoteClientUserRelateVo;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.location.convertor.ClientUserRelateConvertor;
import com.swd.ljdw.location.entity.po.ClientUserRelate;
import com.swd.ljdw.location.feign.service.ClientUserRelateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ClientUserRelateServiceImpl implements ClientUserRelateService {

    @Autowired
    private RemoteClientUserRelateService remoteClientUserRelateService;

    @Override
    public ClientUserRelate selectByUserIdAndTargetUserId(Long userId, Long targetUserId) {
        JsonResult<RemoteClientUserRelateVo> jsonResult = remoteClientUserRelateService.selectByUserIdAndTargetUserId(userId, targetUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ClientUserRelateConvertor.INSTANCE::voToPo)
                .orElse(null);
    }

}
