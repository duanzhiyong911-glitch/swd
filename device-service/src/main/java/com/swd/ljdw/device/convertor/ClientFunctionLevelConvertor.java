package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionLevelVo;
import com.swd.ljdw.api.pojo.function.pack.RemoteClientTrackRangeVo;
import com.swd.ljdw.device.entity.pojo.ClientFunctionLevel;
import com.swd.ljdw.device.entity.pojo.ClientTrackRangeVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientFunctionLevelConvertor {

    ClientFunctionLevelConvertor INSTANCE = Mappers.getMapper(ClientFunctionLevelConvertor.class);

    List<ClientFunctionLevel> remoteVoListToPoList(List<RemoteClientFunctionLevelVo> voList);

    ClientTrackRangeVo remoteTrackRangeVoToVo(RemoteClientTrackRangeVo remoteClientTrackRangeVo);

}
