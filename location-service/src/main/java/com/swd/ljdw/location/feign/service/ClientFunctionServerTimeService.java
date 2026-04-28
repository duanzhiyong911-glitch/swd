package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.location.entity.po.ClientFunctionServerTime;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientFunctionServerTimeService {

    List<ClientFunctionServerTime> selectByDeviceId(Long deviceId, Long funcId);

}
