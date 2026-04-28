package com.swd.ljdw.device.convertor;

import com.swd.ljdw.api.pojo.device.AccHistoryDto;
import com.swd.ljdw.device.entity.po.AccHistory;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 转换器
 * @author ivanhuang
 */
@Mapper
public interface AccHistoryConvertor {

    AccHistoryConvertor INSTANCE = Mappers.getMapper(AccHistoryConvertor.class);

    /**
     * po转dto
     * @param accHistory po
     * @return dto
     */
    List<AccHistoryDto> saveDtoFromPo(List<AccHistory> accHistory);

}
