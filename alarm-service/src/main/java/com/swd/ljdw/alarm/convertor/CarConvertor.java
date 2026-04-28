package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.mid.CarUserDto;
import com.swd.ljdw.alarm.entity.dto.res.CarBaseVo;
import com.swd.ljdw.alarm.entity.dto.res.CarVo;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.location.third.CarDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/22
 */
@Mapper
public interface CarConvertor {
    CarConvertor INSTANCE = Mappers.getMapper(CarConvertor.class);

    CarVo dtoToVo(RemoteCarResDto remoteCarResDto);

    List<CarVo> dtoListToVoList(List<RemoteCarResDto> remoteCarResDtoList);

    CarUserDto remoteCarResDtoToCarUserDto(RemoteCarResDto remoteCarResDto);
    CarBaseVo remoteCarResDtoToCarBaseVo(RemoteCarResDto remoteCarResDto);

    List<CarBaseVo> remoteCarResDtoListToCarBaseVoList(List<RemoteCarResDto> remoteCarResDtoList);


    CarDto remoteResDtoToDto(RemoteCarResDto remoteCarResDto);
    List<CarVo> remoteDtoToVoList(List<CarDto> carDtos);

}
