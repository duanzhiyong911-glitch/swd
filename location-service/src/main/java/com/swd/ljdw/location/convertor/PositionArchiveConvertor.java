package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.device.RemotePositionArchive;
import com.swd.ljdw.api.pojo.location.position.PositionArchiveDto;
import com.swd.ljdw.location.entity.po.PositionArchive;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2023/8/8
 */
@Mapper
public interface PositionArchiveConvertor {
    PositionArchiveConvertor INSTANCE = Mappers.getMapper(PositionArchiveConvertor.class);
    PositionArchiveDto poToDto(PositionArchive po);
    PositionArchive dtoToPo(PositionArchiveDto dto);
    RemotePositionArchive local2Remote(PositionArchive dto);
    List<RemotePositionArchive> localList2Remote(List<PositionArchive> dto);
}
