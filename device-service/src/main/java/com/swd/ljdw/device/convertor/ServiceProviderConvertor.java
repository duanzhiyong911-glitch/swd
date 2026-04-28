package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.function.pack.RemoteSystemMessageDto;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProviderDTO;
import com.swd.ljdw.device.entity.dto.ServiceProviderDTO;
import com.swd.ljdw.device.entity.pojo.SystemMessage;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author zcone
 */
@Mapper
public interface ServiceProviderConvertor {

    ServiceProviderConvertor INSTANCE = Mappers.getMapper(ServiceProviderConvertor.class);

    ServiceProviderDTO remoteDtoToDto(RemoteServiceProviderDTO remoteServiceProviderDTO);

}
