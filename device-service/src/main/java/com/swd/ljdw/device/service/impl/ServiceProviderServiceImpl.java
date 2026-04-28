package com.swd.ljdw.device.service.impl;

import com.swd.ljdw.api.feign.user.RemoteServiceProviderService;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProviderDTO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.device.convertor.ServiceProviderConvertor;
import com.swd.ljdw.device.entity.dto.ServiceProviderDTO;
import com.swd.ljdw.device.service.ServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ServiceProviderServiceImpl implements ServiceProviderService {

    @Autowired
    private RemoteServiceProviderService remoteServiceProviderService;

    @Override
    public ServiceProviderDTO selectByBisUserId(Long bisUserId) {
        JsonResult<RemoteServiceProviderDTO> jsonResult = remoteServiceProviderService.selectByBisUserId(bisUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public ServiceProviderDTO getByServiceProviderId(Long serviceProviderId) {
        JsonResult<RemoteServiceProviderDTO> jsonResult = remoteServiceProviderService.getByServiceProviderId(serviceProviderId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public ServiceProviderDTO getServiceProviderByImei(String imei) {
        JsonResult<RemoteServiceProviderDTO> jsonResult = remoteServiceProviderService.getServiceProviderByImei(imei);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }


}
