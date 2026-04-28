package com.swd.ljdw.general.convertor;

import com.swd.ljdw.general.entity.dto.mq.GeoKeyClientLogDto;
import com.swd.ljdw.general.entity.po.GeoKeyClientLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/29
 */
@Mapper
public interface GeoKeyClientLogConvertor {
    GeoKeyClientLogConvertor INSTANCE = Mappers.getMapper(GeoKeyClientLogConvertor.class);

    GeoKeyClientLog fromDto(GeoKeyClientLogDto dto);

    List<GeoKeyClientLog> fromDtoList(List<GeoKeyClientLogDto> dtoList);

}
