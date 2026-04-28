package com.swd.ljdw.function.pack.convertor;

import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProvider;
import com.swd.ljdw.api.pojo.user.serviceProvider.RemoteServiceProviderDTO;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProvider;
import com.swd.ljdw.function.pack.entity.pojo.serviceProvider.ServiceProviderDTO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author zcone
 */
@Mapper
public interface ServiceProviderConvertor {

    ServiceProviderConvertor INSTANCE = Mappers.getMapper(ServiceProviderConvertor.class);

    ServiceProvider remotePoToPo(RemoteServiceProvider remoteServiceProvider);

    ServiceProviderDTO remoteDtoToDto(RemoteServiceProviderDTO remoteServiceProviderDTO);

    List<ServiceProviderDTO> remoteDtoListToDtoList(List<RemoteServiceProviderDTO> remoteServiceProviderDTOList);


}
