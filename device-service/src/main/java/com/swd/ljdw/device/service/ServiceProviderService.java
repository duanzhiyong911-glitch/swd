package com.swd.ljdw.device.service;

import com.swd.ljdw.device.entity.dto.ServiceProviderDTO;

/**
 * @author zcone
 */
public interface ServiceProviderService {

    ServiceProviderDTO selectByBisUserId(Long bisUserId);

    ServiceProviderDTO getByServiceProviderId(Long serviceProviderId);

    ServiceProviderDTO getServiceProviderByImei(String imei);

}
