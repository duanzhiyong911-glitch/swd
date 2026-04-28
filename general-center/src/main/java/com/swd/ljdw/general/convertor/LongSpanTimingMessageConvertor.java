package com.swd.ljdw.general.convertor;

import com.swd.ljdw.commons.pojo.LongSpanTimingMessageMsg;
import com.swd.ljdw.general.entity.pojo.LongSpanTimingMessage;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

/**
 * @author 50121
 * @since 2024/7/31
 */
@Mapper
public interface LongSpanTimingMessageConvertor {
    LongSpanTimingMessageConvertor INSTANCE = Mappers.getMapper(LongSpanTimingMessageConvertor.class);

    LongSpanTimingMessage fromMsg(LongSpanTimingMessageMsg message);
}
