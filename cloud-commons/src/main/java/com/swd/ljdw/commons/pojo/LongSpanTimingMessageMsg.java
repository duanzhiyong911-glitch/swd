package com.swd.ljdw.commons.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * @author LSY
 * @since 2024/7/31
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LongSpanTimingMessageMsg {
    /** 消息主题 */
    private String topic;
    /** 消息体 */
    private String messageBody;
    /** 定时时间（UTC） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliverTime;
}
