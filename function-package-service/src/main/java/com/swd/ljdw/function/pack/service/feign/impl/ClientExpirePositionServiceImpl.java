package com.swd.ljdw.function.pack.service.feign.impl;

import com.swd.ljdw.api.feign.location.RemoteClientExpirePositionService;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionDto;
import com.swd.ljdw.function.pack.entity.pojo.phone.ClientExpirePosition;
import com.swd.ljdw.function.pack.service.feign.ClientExpirePositionService;
import com.swd.ljdw.function.pack.util.BeanUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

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


}
