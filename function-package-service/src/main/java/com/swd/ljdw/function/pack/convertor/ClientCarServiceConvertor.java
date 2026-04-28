package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.device.RemoteClientCarServiceVo;
import com.swd.ljdw.api.pojo.user.userdto.RemoteClientUserVo;
import com.swd.ljdw.function.pack.entity.pojo.car.ToClientCarServiceVo;
import com.swd.ljdw.function.pack.entity.pojo.user.ToClientUser;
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
