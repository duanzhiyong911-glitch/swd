package com.swd.ljdw.general.entity.pojo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/7/31
 */
@Data
public class LongSpanTimingMessage {
    private Long messageId;
    private String topic;
    private String messageBody;
    private LocalDateTime deliverTime;
    private LocalDateTime createTime;
}
