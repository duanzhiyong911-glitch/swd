package com.swd.ljdw.location.convertor;

import com.swd.ljdw.api.pojo.location.position.PositionDto;
import com.swd.ljdw.api.pojo.location.position.RemoteHistoryTraceReq;
import com.swd.ljdw.location.entity.dto.position.HistoryTraceReq;
import com.swd.ljdw.location.entity.po.Position;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface PositionConvertor {
    PositionConvertor INSTANCE = Mappers.getMapper(PositionConvertor.class);

    List<PositionDto> toDtoList(List<Position>list);

    List<Position> toLocalList(List<PositionDto>list);

    HistoryTraceReq remoteHisReqToLocal(RemoteHistoryTraceReq req);

    PositionDto toDto(Position position);
}
