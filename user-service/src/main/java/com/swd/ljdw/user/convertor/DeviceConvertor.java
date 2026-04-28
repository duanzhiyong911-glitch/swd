package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteDeviceResDto;
import com.swd.ljdw.user.entity.pojo.Device;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface DeviceConvertor {

    DeviceConvertor INSTANCE = Mappers.getMapper(DeviceConvertor.class);

    Device remoteResDtoToPo(RemoteDeviceResDto resDto);

    List<Device> remoteResDtoListToPoList(List<RemoteDeviceResDto> resDtoList);

}
