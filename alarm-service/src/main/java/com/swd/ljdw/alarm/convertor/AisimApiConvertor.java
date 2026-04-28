package com.swd.ljdw.alarm.convertor;

import com.swd.ljdw.alarm.entity.dto.req.AisimApiFileResDto;
import com.swd.ljdw.alarm.entity.po.AisimApi;
import com.swd.ljdw.api.pojo.alarm.RemoteAisimApiResDto;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * @author LSY
 * @since 2024/11/11
 */
@Mapper
public interface AisimApiConvertor {
    AisimApiConvertor INSTANCE = Mappers.getMapper(AisimApiConvertor.class);

    AisimApi fromAisimApiFileResDto(AisimApiFileResDto resDto);

    List<RemoteAisimApiResDto> toRemoteAisimApiResDtoList(List<AisimApi> aisimApiList);
}
