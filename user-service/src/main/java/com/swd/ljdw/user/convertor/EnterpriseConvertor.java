package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.user.enterprise.*;
import com.swd.ljdw.commons.pojo.sync.EnterpriseJoin;
import com.swd.ljdw.user.entity.dto.req.enterprise.CreateReqDto;
import com.swd.ljdw.user.entity.dto.req.enterprise.UpdateReqDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseBriefInfoResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.EnterpriseTreeResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.ResDto;
import com.swd.ljdw.user.entity.dto.res.enterprise.StatisticResDto;
import com.swd.ljdw.user.entity.po.Enterprise;
import com.swd.ljdw.user.entity.pojo.vo.BelongCustomersVo;
import com.swd.ljdw.user.entity.vo.EnterpriseVo;
import com.swd.ljdw.user.entity.vo.ServiceProviderInfoVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/11/21
 */
@Mapper
public interface EnterpriseConvertor {
    EnterpriseConvertor INSTANCE = Mappers.getMapper(EnterpriseConvertor.class);

    Enterprise fromCreateReqDto(CreateReqDto reqDto);
    Enterprise fromUpdateReqDto(UpdateReqDto reqDto);

    ResDto toResDto(Enterprise enterprise);

    StatisticResDto toStatisticResDto(Enterprise enterprise);

    EnterpriseTreeResDto toEnterpriseTreeResDto(Enterprise enterprise);
    List<EnterpriseTreeResDto> toEnterpriseTreeResDtoList(List<Enterprise> enterpriseList);

    RemoteEnterpriseDto toRemoteEnterpriseDto(Enterprise enterprise);
    List<RemoteEnterpriseDto> toRemoteEnterpriseDtoList(List<Enterprise> enterpriseList);

    EnterpriseBriefInfoResDto toEnterpriseBriefInfoResDto(Enterprise enterprise);
    List<EnterpriseBriefInfoResDto> toEnterpriseBriefInfoResDtoList(List<Enterprise> enterpriseList);

    RemoteEnterpriseBriefInfoDto resDtoToRemoteEnterpriseBriefInfoDto(ResDto resDto);

    RemoteEnterpriseBriefInfoDto toRemoteEnterpriseBriefInfoDto(Enterprise enterprise);

    List<RemoteEnterpriseBriefInfoDto> toRemoteEnterpriseBriefInfoDtoList(List<Enterprise> enterpriseList);

    List<EnterpriseInfoExportVo> enterpriseInfoVoListToEnterpriseInfoExportVoList(List<EnterpriseInfoVo> enterpriseInfoVos);

    EnterpriseInfoExportVo enterpriseInfoVoToEnterpriseInfoExportVo(EnterpriseInfoVo vo);

    BelongCustomersVo toBelongCustomersVo(Enterprise enterprise);

    @Mapping(source = "entName", target = "name")
    ServiceProviderInfoVo resDtoToServiceProviderInfoVo(ResDto parentEnt);

    EnterpriseJoin toEnterpriseJoin(Enterprise enterprise);

    List<EnterpriseJoin> toEnterpriseJoinList(List<Enterprise> enterpriseList);

    CreateReqDto createReqDtoFromCreateEnterpriseReqDto(CreateEnterpriseReqDto createEnterprise);

    CreateEnterpriseResDto resDtoToCreateEnterpriseResDto(ResDto resDto);

    UpdateReqDto fromUpdateEnterpriseReqDto(UpdateEnterpriseReqDto updateEnterpriseReqDto);

    RemoteEntResDto toRemoteEntResDto(Enterprise enterprise);

    EnterpriseVo toEnterpriseVo(Enterprise enterprise);

    List<EnterpriseVo> toEnterpriseVoList(List<Enterprise> enterpriseList);

}
