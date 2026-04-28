package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientCarFunctionVo;
import com.swd.ljdw.user.entity.pojo.ToClientCarFunction;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientCarFunctionConvertor {

    ClientCarFunctionConvertor INSTANCE = Mappers.getMapper(ClientCarFunctionConvertor.class);

    ToClientCarFunction remoteVoToPo(RemoteClientCarFunctionVo remoteClientCarFunctionVo);

}
