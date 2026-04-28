package com.swd.ljdw.device.entity.pojo.vo.label;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description TempHumidStatisticsVo
 * @Author wangyi
 * @Date 2024-08-08
 */
@Data
@Builder
@AllArgsConstructor
public class TempHumidStatisticsVo {
    // 设备id
    private Long deviceId;
    // 设备名称
    private String deviceName;
    // 平均温度（℃）
    private Integer tempAvg;
    // 平均湿度（%）
    private Integer humidAvg;
    // 最高温度
    private Integer tempMax;
    // 最低温度
    private Integer tempMin;
    // 最高湿度
    private Integer humidMax;
    // 最低湿度
    private Integer humidMin;
    // 统计标记（0：都没有，1：只有温度，2：只有湿度，3：全都有）
    private Integer flag;
    // 结果集合
    private List<TempHumidVo> tempHumidList;
    
    public TempHumidStatisticsVo() {
        this.tempAvg = 0;
        this.humidAvg = 0;
        this.tempMax = 0;
        this.tempMin = 0;
        this.humidMax = 0;
        this.humidMin = 0;
        this.flag = 0;
        this.tempHumidList = new ArrayList<>();
    }
}
