package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.RemoteDeviceResDto;
import com.swd.ljdw.location.feign.dto.DeviceDto;
import org.mapstruct.factory.Mappers;

public interface DeviceConvertor {
    DeviceConvertor INSTANCE = Mappers.getMapper(DeviceConvertor.class);

    DeviceDto remoteDto2Dto(RemoteDeviceResDto remoteDeviceResDto);
}
