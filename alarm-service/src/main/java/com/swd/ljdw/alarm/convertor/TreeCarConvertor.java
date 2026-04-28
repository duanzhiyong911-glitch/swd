package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.res.TreeCarVo;
import com.swd.ljdw.api.pojo.device.RemoteCarResDto;
import com.swd.ljdw.api.pojo.device.RemoteTreeCar;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface TreeCarConvertor {
    TreeCarConvertor INSTANCE = Mappers.getMapper(TreeCarConvertor.class);

    TreeCarVo remoteTreeCarToVo(RemoteTreeCar remoteTreeCar);
    List<TreeCarVo> remoteTreeCarListToVoList(List<RemoteTreeCar> remoteTreeCarList);


    TreeCarVo remoteCarResDtoToVo(RemoteCarResDto remoteCarResDto);
    List<TreeCarVo> remoteCarResDtoListToVoList(List<RemoteCarResDto> remoteCarResDtoList);
}
