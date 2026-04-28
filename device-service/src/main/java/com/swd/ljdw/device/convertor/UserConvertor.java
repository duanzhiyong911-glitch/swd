package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.user.userdto.RemoteObjectDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserCount;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import com.swd.ljdw.device.entity.dto.mid.ObjectDto;
import com.swd.ljdw.device.entity.dto.mid.UserCount;
import com.swd.ljdw.device.entity.dto.mid.UserDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserConvertor {

    UserConvertor INSTANCE = Mappers.getMapper(UserConvertor.class);

    RemoteUserResDto userVoToRemoteUserResDto(UserDto userDto);

    UserDto remoteUserResDtoToDto(RemoteUserResDto remoteUserResDto);

    List<UserDto> remoteUserResDtoListToDtoList(List<RemoteUserResDto> remoteUserResDtoList);

    TokenUser toTokenUser(User user);

    User fromTokenUser(TokenUser tokenUser);

    List<UserCount> fromRemoteUserCount(List<RemoteUserCount> remoteUserCount);

    List<ObjectDto> fromRemoteObjectDto(List<RemoteObjectDto> remoteObjectDtos);
}
