package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.mid.EnterpriseDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEntResDto;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author Jaffer
 */
@Mapper
public interface EnterpriseConvertor {

    EnterpriseConvertor INSTANCE = Mappers.getMapper(EnterpriseConvertor.class);

    /**
     * 转换
     * @param remoteEnterprises remoteEnterprises
     * @return List<EnterpriseDto>
     */
    List<EnterpriseDto> remoteEnterpriseToDtoList(List<RemoteEnterprise> remoteEnterprises);

    /**
     * 转换
     * @param remoteEnterprise remoteEnterprise
     * @return List<EnterpriseDto>
     */
    EnterpriseDto remoteEnterpriseToDto(RemoteEnterprise remoteEnterprise);

    /**
     * 转换
     * @param remoteEnterpriseBriefInfoDto remoteEnterpriseBriefInfoDto
     * @return EnterpriseDto
     */
    EnterpriseDto remoteEnterpriseBriefInfoDtoToDto(RemoteEnterpriseBriefInfoDto remoteEnterpriseBriefInfoDto);
    
    RemoteEntResDto enter2Res(RemoteEnterprise remoteEnterprise);

}
