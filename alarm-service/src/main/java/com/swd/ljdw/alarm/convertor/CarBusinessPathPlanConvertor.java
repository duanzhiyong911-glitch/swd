package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.api.pojo.alarm.CarBusinessPathPlanVo;
import com.swd.ljdw.api.pojo.device.RemoteCarFenceBoundGroupReqDto;
import com.swd.ljdw.api.pojo.device.RemoteCarPathPlanResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface CarBusinessPathPlanConvertor {
    CarBusinessPathPlanConvertor INSTANCE = Mappers.getMapper(CarBusinessPathPlanConvertor.class);

    CarBusinessPathPlanVo dtoToVo(RemoteCarFenceBoundGroupReqDto remoteCarFenceBoundGroupReqDto);
    
    List<CarBusinessPathPlanVo> dtoListToVoList(List<RemoteCarPathPlanResDto> remoteCarPathPlanResDtoList);
}
