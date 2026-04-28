package com.swd.ljdw.user.service;

import com.swd.ljdw.user.entity.pojo.ToClientCarFunction;

/**
 * @author zcone
 */
public interface ClientCarFunctionService {

    ToClientCarFunction getCarFunctionByCarIdAndFuncId(Long deviceId, Long funcId);

}
