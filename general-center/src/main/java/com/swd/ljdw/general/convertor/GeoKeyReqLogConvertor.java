package com.swd.ljdw.general.convertor;

import com.swd.ljdw.general.entity.dto.mq.GeoKeyReqLogDto;
import com.swd.ljdw.general.entity.po.GeoKeyClientLog;
import com.swd.ljdw.general.entity.po.GeoKeyReqLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author 50121
 * @since 2023/8/29
 */
@Mapper
public interface GeoKeyReqLogConvertor {
    GeoKeyReqLogConvertor INSTANCE = Mappers.getMapper(GeoKeyReqLogConvertor.class);

    GeoKeyReqLog fromDto(GeoKeyReqLogDto dto);
}
