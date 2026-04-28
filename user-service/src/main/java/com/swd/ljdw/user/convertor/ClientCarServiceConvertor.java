package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.user.entity.pojo.ToClientCarServiceVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientCarServiceConvertor {

    ClientCarServiceConvertor INSTANCE = Mappers.getMapper(ClientCarServiceConvertor.class);

    ToClientCarServiceVo remoteVoToVo(RemoteClientCarServiceVo remoteClientCarServiceVo);

}
