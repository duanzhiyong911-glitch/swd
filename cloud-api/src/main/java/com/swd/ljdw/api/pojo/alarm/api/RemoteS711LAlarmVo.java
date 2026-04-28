package com.swd.ljdw.api.pojo.alarm.api;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description S711L对外api返参
 * @Author ZCone
 * @Since 2022/9/19 17:08
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class RemoteS711LAlarmVo {

    /**
     * 报警类型
     */
    private Integer alarmType;

    /**
     * 报警时间
     */
    private String alarmTime;

    /**
     * 报警地点经度
     */
    private Double lon;

    /**
     * 报警地点纬度
     */
    private Double lat;

    /**
     * 报警地点校准后的经度
     */
    private Double lonC;

    /**
     * 报警地点校准后的纬度
     */
    private Double latC;
}
