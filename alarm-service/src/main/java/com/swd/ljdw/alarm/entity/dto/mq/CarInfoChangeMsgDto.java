package com.swd.ljdw.alarm.entity.dto.mq;

import com.alibaba.fastjson.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

/**
 * @author LSY
 * @since 2023/2/3
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarInfoChangeMsgDto {
    private String imei;
    private List<ChangeMsg> changeList;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime changeTime;

    public CarInfoChangeMsgDto(String imei, String carInfoType, String oldValue, String newValue, LocalDateTime changeTime) {
        this(imei, Collections.singletonList(new ChangeMsg(carInfoType, oldValue, newValue)), changeTime);
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    static class ChangeMsg {
        private String carInfoType;
        private String oldValue;
        private String newValue;
    }
}
