package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.user.employee.RemoteEmployeeEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterprise;
import com.swd.ljdw.api.pojo.user.enterprise.RemoteEnterpriseBriefInfoDto;
import com.swd.ljdw.device.entity.dto.EmployeeEnterpriseDto;
import com.swd.ljdw.device.entity.dto.EnterpriseDto;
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

    /**
     * 转换
     * @param remoteEmployeeEnterprises remoteEmployeeEnterprises
     * @return List<EmployeeEnterpriseDto>
     */
    List<EmployeeEnterpriseDto> remoteEmployeeEnterprisesToDtoList(List<RemoteEmployeeEnterprise> remoteEmployeeEnterprises);

}
