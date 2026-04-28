package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionVo;
import com.swd.ljdw.device.entity.pojo.ClientExpirePosition;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientExpirePositionConvertor {

    ClientExpirePositionConvertor INSTANCE = Mappers.getMapper(ClientExpirePositionConvertor.class);

    ClientExpirePosition remoteVoToPo(RemoteClientExpirePositionVo remoteClientExpirePositionVo);

}
