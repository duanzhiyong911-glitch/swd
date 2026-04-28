package com.swd.ljdw.user.convertor;

import com.swd.ljdw.user.entity.dto.req.ExportPointCardLogReqDto;
import com.swd.ljdw.user.entity.dto.req.QueryPointCardLogReqDto;
import com.swd.ljdw.user.entity.dto.res.PointCardLogResDto;
import com.swd.ljdw.user.entity.dto.res.PointCardResDto;
import com.swd.ljdw.user.entity.pojo.PointCard;
import com.swd.ljdw.user.entity.pojo.PointCardLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/26
 */
@Mapper
public interface PointCardConvertor {
    PointCardConvertor INSTANCE = Mappers.getMapper(PointCardConvertor.class);

    PointCardResDto toPointCardResDto(PointCard pointCard);

    QueryPointCardLogReqDto exportPointCardLogReqDtoToQueryPointCardLogReqDto(ExportPointCardLogReqDto reqDto);

    List<PointCardLogResDto> toPointCardLogResDto(List<PointCardLog> records);
}
