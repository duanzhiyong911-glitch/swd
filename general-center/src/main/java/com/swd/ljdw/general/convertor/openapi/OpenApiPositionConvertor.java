package com.swd.ljdw.general.convertor.openapi;

import com.swd.ljdw.api.pojo.location.business.StopDetail;
import com.swd.ljdw.api.pojo.location.mileage.MileageDaySta;
import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.PositionHistoryReqDto;
import com.swd.ljdw.api.pojo.location.statistics.RemoteStopDetailVo;
import com.swd.ljdw.general.entity.openapi.dto.OpenApiPositionHistoryDto;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiMileageDayStaVo;
import com.swd.ljdw.general.entity.openapi.vo.OpenApiPositionVo;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @Description OpenApiPositionConvertor
 * @Author wangyi
 * @Date 2025-02-15
 */
@Mapper
public interface OpenApiPositionConvertor {
    OpenApiPositionConvertor INSTANCE = Mappers.getMapper(OpenApiPositionConvertor.class);
    
    List<OpenApiPositionVo> positionToOpenApiVo(List<PositionDto> list);
    
    List<OpenApiMileageDayStaVo> mileageToOpenApiVo(List<MileageDaySta> list);
    
    PositionHistoryReqDto openApiToPositionHistoryDto(OpenApiPositionHistoryDto openApiPositionHistoryDto);
    
    List<StopDetail> remoteStopDetailToOpenApiVo(List<RemoteStopDetailVo> remoteStopDetailVos);
}
