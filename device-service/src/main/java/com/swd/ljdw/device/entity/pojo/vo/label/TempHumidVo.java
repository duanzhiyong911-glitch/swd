package com.swd.ljdw.device.entity.pojo.vo.label;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description TempHumidVo
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TempHumidVo {
    // 时间UTC0
    private String pointDt;
    // 有效温度数路
    private Integer tempCount;
    // 温度
    private Integer temperature;
    // 温度1
    private Integer temperature1;
    // 温度2
    private Integer temperature2;
    // 温度3
    private Integer temperature3;
    // 湿度
    private Integer humidity;
    // 纬度
    private Double lat;
    // 经度
    private Double lon;
    // 纬度（校正后）
    private Double latc;
    // 经度（校正后）
    private Double lonc;
}
