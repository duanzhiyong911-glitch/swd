package com.swd.ljdw.api.pojo.alarm;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description StealIntervalsReqDto
 * @Author wangyi
 * @Date 2024-11-02
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StealIntervalsReqDto {
    private String imei;
    private String startTime;
    private String endTime;
}
