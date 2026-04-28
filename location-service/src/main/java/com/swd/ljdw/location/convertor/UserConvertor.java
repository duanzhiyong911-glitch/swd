package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.third.UserDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserConvertor {

    UserConvertor INSTANCE = Mappers.getMapper(UserConvertor.class);


    RemoteUserResDto toremoteUserResDto(TokenUser userDto);
    UserDto remoteResDto2Dto( RemoteUserResDto remoteUserResDto);

    List<UserDto> remoteUserResDto2Dto(List<RemoteUserResDto> remoteUserResDto);

    UserDto toUserDto( User user);
}
