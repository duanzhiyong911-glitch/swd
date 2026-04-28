package com.swd.ljdw.location.convertor;

import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2023/8/24
 */
@Mapper
public interface TreeCarConvertor {
    TreeCarConvertor INSTANCE = Mappers.getMapper(TreeCarConvertor.class);

//    TreeCarVo remoteTreeCarToVo(RemoteTreeCar remoteTreeCar);
//    List<TreeCarVo> remoteTreeCarListToVoList(List<RemoteTreeCar> remoteTreeCarList);
//
//
//    TreeCarVo remoteCarResDtoToVo(RemoteCarResDto remoteCarResDto);
//    List<TreeCarVo> remoteCarResDtoListToVoList(List<RemoteCarResDto> remoteCarResDtoList);
}
