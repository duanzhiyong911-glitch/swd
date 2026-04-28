package com.swd.ljdw.device.entity.pojo.vo.label;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

/**
 * @Description LabelAlarmSwitchVo
 * @Author wangyi
 * @Date 2024-08-07
 */
@Data
@Builder
@AllArgsConstructor
public class LabelAlarmSwitchVo {
    // 高温阈值（℃）
    private Integer valueHigh;
    // 高温报警开关（0，关；1，开）
    private Integer isOpenHigh;
    // 低温阈值（℃）
    private Integer valueLow;
    // 低温报警开关（0，关；1，开）
    private Integer isOpenLow;
    // 缓冲时间（s）
    private Long bufferTime;
    
    public LabelAlarmSwitchVo() {
        this.isOpenHigh = 0;
        this.isOpenLow = 0;
        this.bufferTime = 1800L;
    }
}
