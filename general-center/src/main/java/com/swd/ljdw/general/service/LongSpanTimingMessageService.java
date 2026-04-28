package com.swd.ljdw.general.service;

import com.swd.ljdw.general.entity.pojo.LongSpanTimingMessage;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/7/31
 */
public interface LongSpanTimingMessageService {
    void insert(LongSpanTimingMessage longSpanTimingMessage);

    void dispatchBefore(LocalDateTime dateTime);

    void delete(Long messageId);
}
