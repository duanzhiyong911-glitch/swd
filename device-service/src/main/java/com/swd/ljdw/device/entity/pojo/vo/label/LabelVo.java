package com.swd.ljdw.device.entity.pojo.vo.label;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description LabelVo
 * @Author wangyi
 * @Date 2024-08-07
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LabelVo {
    // 数据库主键id
    private Long labelId;
    // 子标签id
    private String tagId;
    // 子标签昵称
    private String tagName;
    // 温度（℃）
    private Integer temperature;
    // 湿度（%）
    private Integer humidity;
    // 电量（%）
    private Integer power;
    // 子标签报警设置
    private LabelAlarmSwitchVo labelAlarmSwitch;
}
