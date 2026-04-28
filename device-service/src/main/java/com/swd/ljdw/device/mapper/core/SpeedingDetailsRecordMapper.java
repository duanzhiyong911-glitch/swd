package com.swd.ljdw.device.mapper.core;


import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsExportDto;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsReqDto;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;
import org.apache.ibatis.cursor.Cursor;

import java.util.List;

/**
 * <p>
 * 超速详单记录表 Mapper 接口
 * </p>
 *
 * @author ch
 * @since 2025-03-18
 */
public interface SpeedingDetailsRecordMapper extends BaseMapper<SpeedingDetailsRecord> {

    List<SpeedingDetailsRecord> getOverSpeed(RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto);

    Integer getOverSpeedCount(RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto);

    List<SpeedingDetailsRecord> getExportTaskOverSpeedList(RemoteSpeedDetailsExportDto remoteSpeedDetailsExportDto);


    Cursor<SpeedingDetailsRecord> queryByCursorExportTaskOverSpeedList(RemoteSpeedDetailsExportDto remoteSpeedDetailsExportDto);
}
