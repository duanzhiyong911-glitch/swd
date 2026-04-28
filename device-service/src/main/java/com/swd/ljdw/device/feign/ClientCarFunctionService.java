package com.swd.ljdw.device.feign;

import com.swd.ljdw.device.entity.pojo.ClientCarFunctionDto;

/**
 * @author zcone
 */
public interface ClientCarFunctionService {

    /**
     * 连表查询server_time
     * @param deviceId 设备Id
     * @param funcId 功能id
     * @return ClientCarFunctionDto
     */
    ClientCarFunctionDto selectUnionServerTime(Long deviceId, Long funcId);

}
