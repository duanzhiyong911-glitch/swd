package com.swd.ljdw.device.convertor;


import com.swd.ljdw.api.pojo.function.pack.RemoteClientOrderVo;
import com.swd.ljdw.device.entity.pojo.ClientOrder;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ClientOrderConvertor {

    ClientOrderConvertor INSTANCE = Mappers.getMapper(ClientOrderConvertor.class);

    ClientOrder remoteVoToPo(RemoteClientOrderVo remoteClientOrderVo);

}
