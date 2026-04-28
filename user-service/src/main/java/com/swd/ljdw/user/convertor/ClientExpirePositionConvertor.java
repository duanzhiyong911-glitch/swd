package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteClientUserCarBoundVo;
import com.swd.ljdw.api.pojo.location.position.RemoteClientExpirePositionVo;
import com.swd.ljdw.user.entity.pojo.ToClientUserCarBound;
import com.swd.ljdw.user.entity.pojo.phone.ClientExpirePosition;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientExpirePositionConvertor {

    ClientExpirePositionConvertor INSTANCE = Mappers.getMapper(ClientExpirePositionConvertor.class);

    ClientExpirePosition remoteVoToPo(RemoteClientExpirePositionVo remoteClientExpirePositionVo);

}
