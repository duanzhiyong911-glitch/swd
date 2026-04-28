package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.alarm.RemoteUserPushInfoVo;
import com.swd.ljdw.user.entity.pojo.UserPushInfo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface UserPushInfoConvertor {

    UserPushInfoConvertor INSTANCE = Mappers.getMapper(UserPushInfoConvertor.class);

    UserPushInfo remoteVoToPo(RemoteUserPushInfoVo remoteUserPushInfoVo);

}
