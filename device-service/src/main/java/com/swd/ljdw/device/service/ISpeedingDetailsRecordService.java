package com.swd.ljdw.device.service;


import com.baomidou.mybatisplus.extension.service.IService;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsExportDto;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsReqDto;

import java.util.List;

/**
 * <p>
 * 超速详单记录表 服务类
 * </p>
 *
 * @author ch
 * @since 2025-03-18
 */
public interface ISpeedingDetailsRecordService extends IService<SpeedingDetailsRecord> {

    List<SpeedingDetailsRecord> getOverSpeed(RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto);

    Integer getOverSpeedCount(RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto);

    List<SpeedingDetailsRecord> getExportTaskOverSpeedList(RemoteSpeedDetailsExportDto remoteSpeedDetailsExportDto);

}
