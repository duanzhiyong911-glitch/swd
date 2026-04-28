package com.swd.ljdw.general.feign;

import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsExportDto;
import com.swd.ljdw.general.entity.dto.feign.SpeedingDetailsReqDto;

import java.util.List;


/**
 * @author 20438
 */
public interface SpeedDetailsRecordService {

	List<SpeedingDetailsRecord> getOverSpeed(SpeedingDetailsReqDto speedingDetailsReqDto);

	Integer getOverSpeedCount(SpeedingDetailsReqDto speedingDetailsReqDto);

	List<SpeedingDetailsRecord> getExportTaskOverSpeedList(SpeedingDetailsExportDto speedingDetailsExportDto);
}