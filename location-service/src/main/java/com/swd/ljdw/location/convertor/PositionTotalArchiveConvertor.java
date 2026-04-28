package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.position.PositionTotalArchiveDto;
import com.swd.ljdw.location.entity.po.PositionTotalArchive;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface PositionTotalArchiveConvertor {
    PositionTotalArchiveConvertor INSTANCE = Mappers.getMapper(PositionTotalArchiveConvertor.class);
    PositionTotalArchiveDto poToDto(PositionTotalArchive po);
    PositionTotalArchive dtoToPo(PositionTotalArchiveDto dto);

    List<PositionTotalArchiveDto> toDtoList(List<PositionTotalArchive> list);
}
