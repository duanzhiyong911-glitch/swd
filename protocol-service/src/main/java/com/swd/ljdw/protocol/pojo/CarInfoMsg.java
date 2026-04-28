package com.swd.ljdw.protocol.pojo;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * @author LSY
 * @since 2023/2/2
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CarInfoMsg {
    private String imei;
    private Map<String, String> carInfoMap;
    /** UTC时间 */
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dateTime;
}
