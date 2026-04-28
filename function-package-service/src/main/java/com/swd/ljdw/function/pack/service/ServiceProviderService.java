package com.swd.ljdw.function.pack.service;

import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProvider;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;

import java.util.List;

/**
 * @author zcone
 */
public interface ServiceProviderService {

    List<ServiceProviderDTO> getLinkById(Long id);

    List<ServiceProviderDTO> getLinkByIdWithPlatform(Long id);

    ServiceProviderDTO selectByBisUserId(Long bisUserId);

    List<Long> getServiceProviderSubordinate(Long bisUserId);

    ServiceProviderDTO getByServiceProviderId(Long serviceProviderId);

    ServiceProviderDTO getServiceProviderByImei(String imei);

    /**
     * 根据设备id获取服务商信息
     * @param carId 设备id
     */
    ServiceProvider getServiceProviderInfoByCarId(Long carId);
    
}
