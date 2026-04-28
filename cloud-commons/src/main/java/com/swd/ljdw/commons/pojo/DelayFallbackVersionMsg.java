package com.swd.ljdw.commons.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * @author LSY
 * @since 2024/8/1
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DelayFallbackVersionMsg {
    private List<Long> carIdList;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deliverTime;
}
