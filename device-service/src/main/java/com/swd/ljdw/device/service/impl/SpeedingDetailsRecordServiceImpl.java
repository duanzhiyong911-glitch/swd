package com.swd.ljdw.device.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsExportDto;
import com.swd.ljdw.api.pojo.device.SpeedingDetailsRecord;

import com.swd.ljdw.api.pojo.device.RemoteSpeedDetailsReqDto;
import com.swd.ljdw.device.mapper.core.SpeedingDetailsRecordMapper;
import com.swd.ljdw.device.service.ISpeedingDetailsRecordService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * <p>
 * 超速详单记录表 服务实现类
 * </p>
 *
 * @author ch
 * @since 2025-03-18
 */
@Service
public class SpeedingDetailsRecordServiceImpl extends ServiceImpl<SpeedingDetailsRecordMapper, SpeedingDetailsRecord> implements ISpeedingDetailsRecordService {

    @Override
    public List<SpeedingDetailsRecord> getOverSpeed(RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto) {
        return baseMapper.getOverSpeed(remoteSpeedDetailsReqDto);
    }

    @Override
    public Integer getOverSpeedCount(RemoteSpeedDetailsReqDto remoteSpeedDetailsReqDto) {
        return baseMapper.getOverSpeedCount(remoteSpeedDetailsReqDto);
    }

    @Override
    public List<SpeedingDetailsRecord> getExportTaskOverSpeedList(RemoteSpeedDetailsExportDto remoteSpeedDetailsExportDto) {
        return baseMapper.getExportTaskOverSpeedList(remoteSpeedDetailsExportDto);
    }

}
