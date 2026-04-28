package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.function.pack.entity.dto.mid.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserConvertor {

    UserConvertor INSTANCE = Mappers.getMapper(UserConvertor.class);

    RemoteUserResDto userVoToRemoteUserResDto(UserDto userDto);

    UserDto remoteUserResDtoToDto(RemoteUserResDto remoteUserResDto);

    List<UserDto> remoteUserResDtoListToDtoList(List<RemoteUserResDto> remoteUserResDtoList);

}
