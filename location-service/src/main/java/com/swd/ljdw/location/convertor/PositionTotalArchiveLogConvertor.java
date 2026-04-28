package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveLogDto;
import com.swd.ljdw.location.entity.po.PositionTotalArchiveLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface PositionTotalArchiveLogConvertor {
    PositionTotalArchiveLogConvertor INSTANCE = Mappers.getMapper(PositionTotalArchiveLogConvertor.class);
    List<PositionTotalArchiveLogDto> toDtoList(List<PositionTotalArchiveLog> list);
    PositionTotalArchiveLog dtoToPO(PositionTotalArchiveLogDto dto);
}
