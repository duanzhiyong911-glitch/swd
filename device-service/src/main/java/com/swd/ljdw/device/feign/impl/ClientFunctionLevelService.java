package com.swd.ljdw.device.feign.impl;

import com.swd.ljdw.device.entity.pojo.ClientFunctionLevel;
import com.swd.ljdw.device.entity.pojo.ClientTrackRangeVo;

import java.util.Date;
import java.util.List;

/**
 * @author zcone
 */
public interface ClientFunctionLevelService {

    List<ClientFunctionLevel> getFuncParamByFuncCode(Long carId, Long funcId, String time);

    ClientTrackRangeVo getTrackUsedDay(Long carId);

    void updateExpTime(Long id, Date expTime);

}
