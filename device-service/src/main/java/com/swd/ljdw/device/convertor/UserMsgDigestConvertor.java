package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.user.usermsgdigestdto.RemoteUserMsgDigest;
import com.swd.ljdw.device.entity.dto.mid.UserMsgDigestDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description
 * @Author ZCone
 * @Since 2023/8/31 9:39
 */
@Mapper
public interface UserMsgDigestConvertor {

    UserMsgDigestConvertor INSTANCE = Mappers.getMapper(UserMsgDigestConvertor.class);

    UserMsgDigestDto remoteDtoToDto(RemoteUserMsgDigest remoteUserMsgDigest);

    List<UserMsgDigestDto> remoteDtoListToDtoList(List<RemoteUserMsgDigest> remoteUserMsgDigestList);

    RemoteUserMsgDigest dtoToRemoteDto(UserMsgDigestDto userMsgDigestDto);

    List<RemoteUserMsgDigest> dtoListToRemoteDtoList(List<UserMsgDigestDto> userMsgDigestDtoList);

}
