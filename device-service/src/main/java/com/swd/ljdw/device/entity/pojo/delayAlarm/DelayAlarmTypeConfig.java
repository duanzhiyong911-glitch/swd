package com.swd.ljdw.device.entity.pojo.delayAlarm;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * @author xJh
 * @date 2025/7/1
 * 设备延迟告警配置（仅记录型号与告警类型的映射关系）
 * 【不依赖于点位的定时任务触发报警都可以使用该配置】
 **/
@Data
@TableName("delay_alarm_type_config")
public class DelayAlarmTypeConfig {

    /** 主键ID */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设备型号 */
    private Integer type;

    /** 告警ID */
    private Integer alarmId;

    /**
     * 告警开关类型 ID
     */
    private Integer switchAlarmTypeId;

    /** 是否开启 */
    private Boolean isOpen;
}
