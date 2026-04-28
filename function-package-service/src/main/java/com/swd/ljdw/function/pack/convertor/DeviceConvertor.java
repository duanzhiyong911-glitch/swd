package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.device.RemoteDeviceResDto;
import com.swd.ljdw.function.pack.entity.dto.mid.Device;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface DeviceConvertor {

    DeviceConvertor INSTANCE = Mappers.getMapper(DeviceConvertor.class);

    Device resDtoToPo(RemoteDeviceResDto resDto);

    List<Device> resDtoListToPoList(List<RemoteDeviceResDto> resDtoList);

}
