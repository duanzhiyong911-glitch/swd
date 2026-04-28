package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientFunctionAddVo;
import com.swd.ljdw.user.entity.pojo.ClientFunctionAdd;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ClientFunctionAddConvertor {

    ClientFunctionAddConvertor INSTANCE = Mappers.getMapper(ClientFunctionAddConvertor.class);

    List<ClientFunctionAdd> remoteVoListToPoList(List<RemoteClientFunctionAddVo> voList);

}
