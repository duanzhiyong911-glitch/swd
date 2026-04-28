package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.po.UserMsgDigest;
import com.swd.ljdw.api.pojo.user.usermsgdigestdto.RemoteUserMsgDigest;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/9/14
 */
@Mapper
public interface UserMsgDigestConvertor {
    UserMsgDigestConvertor INSTANCE = Mappers.getMapper(UserMsgDigestConvertor.class);

    RemoteUserMsgDigest toDto(UserMsgDigest userMsgDigest);

    List<RemoteUserMsgDigest> toDtoList(List<UserMsgDigest> userMsgDigestes);
}
