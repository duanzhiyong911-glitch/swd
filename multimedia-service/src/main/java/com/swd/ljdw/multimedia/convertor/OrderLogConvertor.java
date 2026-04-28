package com.swd.ljdw.multimedia.convertor;

import com.swd.ljdw.api.pojo.alarm.MachineAlarmVo;
import com.swd.ljdw.api.pojo.device.RemoteOrderLogResDto;
import com.swd.ljdw.multimedia.entity.dto.MachineAlarmDto;
import com.swd.ljdw.multimedia.entity.dto.OrderLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author admin
 */
@Mapper
public interface OrderLogConvertor {

    OrderLogConvertor INSTANCE = Mappers.getMapper(OrderLogConvertor.class);

    /**
     * RemoteOrderLogResDto转OrderLog
     * @param remoteOrderLogResDto
     * @return
     */
    OrderLog RemoteOrderLogResDtoToOrderLog(RemoteOrderLogResDto remoteOrderLogResDto);


}
