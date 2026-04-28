package com.swd.ljdw.general.mapper.core;

import com.swd.ljdw.general.entity.pojo.LongSpanTimingMessage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2024/7/31
 */
@Mapper
public interface LongSpanTimingMessageMapper {
    void insert(LongSpanTimingMessage longSpanTimingMessage);

    List<LongSpanTimingMessage> getBeforeDateTimeAfterId(@Param("dateTime") LocalDateTime dateTime, @Param("lastId") Long lastId, @Param("batchSize") Integer batchSize);

    void deleteById(@Param("messageId") Long messageId);
}
