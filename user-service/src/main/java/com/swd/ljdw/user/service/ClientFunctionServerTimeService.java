package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.ClientFunctionServerTime;

import java.util.List;

/**
 * @author zcone
 */
public interface ClientFunctionServerTimeService {

    List<ClientFunctionServerTime> selectByDeviceId(Long deviceId, Long funcId);

}
