package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteClientCarFunctionVo;
import com.swd.ljdw.device.entity.pojo.ClientCarFunctionDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientCarFunctionConvertor {

    ClientCarFunctionConvertor INSTANCE = Mappers.getMapper(ClientCarFunctionConvertor.class);

    ClientCarFunctionDto remoteVoToDto(RemoteClientCarFunctionVo remoteClientCarFunctionVo);

}
