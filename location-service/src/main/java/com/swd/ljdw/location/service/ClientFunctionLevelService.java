package com.swd.ljdw.location.service;

import com.swd.ljdw.location.entity.dto.appToClient.res.ClientTrackRangeVo;

/**
 * @author zcone
 */
public interface ClientFunctionLevelService {

    ClientTrackRangeVo getTrackUsedDay(Long carId);

}
