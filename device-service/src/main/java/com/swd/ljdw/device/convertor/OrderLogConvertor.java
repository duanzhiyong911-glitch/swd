package com.swd.ljdw.device.convertor;

import com.swd.ljdw.device.entity.dto.OrderLogDto;
import com.swd.ljdw.device.entity.po.OrderLog;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * 转换器
 *
 * @author ivanhuang
 */
@Mapper
public interface OrderLogConvertor {

    OrderLogConvertor INSTANCE = Mappers.getMapper(OrderLogConvertor.class);

    /**
     * po转dto
     *
     * @param orderLog po
     * @return dto
     */
    OrderLogDto saveDtoFromPo(OrderLog orderLog);

    /**
     * dto转po
     * @param orderLogDto dto
     * @return po
     */
    OrderLog savePoFromDto(OrderLogDto orderLogDto);

}
