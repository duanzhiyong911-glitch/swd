package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionServerTimeVo;
import com.swd.ljdw.location.entity.po.ClientFunctionServerTime;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientFunctionServerTimeConvertor {

    ClientFunctionServerTimeConvertor INSTANCE = Mappers.getMapper(ClientFunctionServerTimeConvertor.class);

    List<ClientFunctionServerTime> remoteVoListToPoList(List<RemoteClientFunctionServerTimeVo> voList);

}
