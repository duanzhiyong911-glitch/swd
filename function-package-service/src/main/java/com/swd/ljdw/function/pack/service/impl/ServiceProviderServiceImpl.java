package com.swd.ljdw.function.pack.service.impl;

import com.swd.ljdw.api.feign.user.RemoteServiceProviderService;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProvider;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProviderDTO;
import com.swd.ljdw.commons.result.JsonResult;
import com.swd.ljdw.function.pack.convertor.ServiceProviderConvertor;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProvider;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import com.swd.ljdw.function.pack.service.ServiceProviderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * @author zcone
 */
@Service
public class ServiceProviderServiceImpl implements ServiceProviderService {

    @Autowired
    private RemoteServiceProviderService remoteServiceProviderService;

    @Override
    public List<ServiceProviderDTO> getLinkById(Long id) {
        JsonResult<List<RemoteServiceProviderDTO>> jsonResult = remoteServiceProviderService.getLinkById(id);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(null);
    }

    @Override
    public List<ServiceProviderDTO> getLinkByIdWithPlatform(Long id) {
        JsonResult<List<RemoteServiceProviderDTO>> jsonResult = remoteServiceProviderService.getLinkByIdWithPlatform(id);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remoteDtoListToDtoList)
                .orElse(null);
    }

    @Override
    public ServiceProviderDTO selectByBisUserId(Long bisUserId) {
        JsonResult<RemoteServiceProviderDTO> jsonResult = remoteServiceProviderService.selectByBisUserId(bisUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remoteDtoToDto)
                .orElse(null);
    }

    @Override
    public List<Long> getServiceProviderSubordinate(Long bisUserId) {
        JsonResult<List<Long>> jsonResult = remoteServiceProviderService.getServiceProviderSubordinate(bisUserId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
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

    /**
     * 根据设备id获取服务商信息
     * @param carId 设备id
     */
    @Override
    public ServiceProvider getServiceProviderInfoByCarId(Long carId) {
        JsonResult<RemoteServiceProvider> jsonResult = remoteServiceProviderService.getServiceProviderInfoByCarId(carId);
        return Optional.ofNullable(jsonResult)
                .map(JsonResult::getData)
                .map(ServiceProviderConvertor.INSTANCE::remotePoToPo)
                .orElse(null);
    }

}
