package com.swd.ljdw.user.convertor;

import com.swd.ljdw.api.pojo.device.RemoteCarStatisticResDto;
import com.swd.ljdw.user.entity.dto.res.department.GetDeptManagementResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2024/2/18
 */
@Mapper
public interface GetDeptManagementPageResDtoConvertor {
    GetDeptManagementPageResDtoConvertor INSTANCE = Mappers.getMapper(GetDeptManagementPageResDtoConvertor.class);

    GetDeptManagementResDto fromRemoteCarStatisticResDto(RemoteCarStatisticResDto remoteCarStatisticResDto);

    List<GetDeptManagementResDto> fromRemoteCarStatisticResDtoList(List<RemoteCarStatisticResDto> remoteCarStatisticResDtos);
}
