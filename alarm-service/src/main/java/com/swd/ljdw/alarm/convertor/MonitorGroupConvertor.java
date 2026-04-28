package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.MonitorGroupVo;
import com.swd.ljdw.api.pojo.device.RemoteMonitorGroupVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/25
 */
@Mapper
public interface MonitorGroupConvertor {
    MonitorGroupConvertor INSTANCE = Mappers.getMapper(MonitorGroupConvertor.class);

    List<MonitorGroupVo> remoteToDto(List<RemoteMonitorGroupVo> remoteMonitorGroupVos);
}
