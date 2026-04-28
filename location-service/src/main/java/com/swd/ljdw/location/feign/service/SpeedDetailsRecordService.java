package com.swd.ljdw.location.feign.service;

import com.swd.ljdw.api.pojo.device.*;
import com.swd.ljdw.location.entity.dto.business.SpeedingDetailsReqDto;

import java.util.List;


/**
 * @author 20438
 */
public interface SpeedDetailsRecordService {

	List<SpeedingDetailsRecord> getOverSpeed(SpeedingDetailsReqDto speedingDetailsReqDto);

	Integer getOverSpeedCount(SpeedingDetailsReqDto speedingDetailsReqDto);

}