package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientTrackRangeVo;
import com.swd.ljdw.location.entity.dto.appToClient.res.ClientTrackRangeVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientFunctionLevelConvertor {

    ClientFunctionLevelConvertor INSTANCE = Mappers.getMapper(ClientFunctionLevelConvertor.class);

    ClientTrackRangeVo remoteVoToVo(RemoteClientTrackRangeVo remoteClientTrackRangeVo);

}
