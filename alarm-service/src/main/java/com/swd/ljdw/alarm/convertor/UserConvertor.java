package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.mid.UserVo;
import com.swd.ljdw.alarm.entity.po.UserMsgDigest;
import com.swd.ljdw.api.pojo.alarm.UserDto;
import com.swd.ljdw.api.pojo.user.userdto.RemoteUserResDto;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.RemoteUserMsgDigest;
import com.swd.ljdw.commons.pojo.TokenUser;
import com.swd.ljdw.commons.pojo.User;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface UserConvertor {

    UserConvertor INSTANCE = Mappers.getMapper(UserConvertor.class);

    UserVo dtoToVo(UserDto userDto);

    UserVo remoteUserResDtoToVo(RemoteUserResDto remoteUserResDto);
    List<UserVo> remoteUserResDtoListToVoList(List<RemoteUserResDto> remoteUserResDtoList);

    TokenUser fromVo(UserVo byUserId);

    List<UserMsgDigest> remoteUserMsgDigestToPo(List<RemoteUserMsgDigest> remoteUserMsgDigestList);

    List<RemoteUserMsgDigest> userMsgDigestToRemoteList(List<UserMsgDigest> userMsgDigestList);

    RemoteUserMsgDigest userMsgDigestToRemote(UserMsgDigest userMsgDigest);
}
