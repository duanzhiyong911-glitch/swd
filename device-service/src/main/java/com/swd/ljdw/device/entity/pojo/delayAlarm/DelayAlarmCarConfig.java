package com.swd.ljdw.device.entity.pojo.delayAlarm;

import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * 车辆延迟告警配置实体类
 * 存储每辆车的延迟告警配置信息，不依赖于点位的定时任务触发报警都可以使用该配置
 * 
 * <p>唯一性约束：delayAlarmTypeConfigId + carId 确定唯一值</p>
 *  可以优化成逻辑删除,但是需要考虑的点比较多
 * @author xJh
 * @date 2025/7/1
 */
@Data
@TableName("delay_alarm_car_config")
public class DelayAlarmCarConfig {
    
    /** 主键ID */
    private Long id;

    /** 车辆ID */
    private Long carId;

    /** 设备IMEI号 */
    private String imei;

    /** 
     * 告警判断阈值/延迟告警时间
     * 单位：分钟
     * 
     * <p>说明：直接存储阈值，避免每辆车都要查询Redis获取告警配置</p>
     */
    private Integer value;

    /** 延迟告警类型配置ID */
    private Long delayAlarmTypeConfigId;

    /**
     * 延迟队列推送状态
     * 
     * <ul>
     * <li>-1：无需推送</li>
     * <li>0：需要推送</li>
     * <li>1：已经推送</li>
     * </ul>
     * 
     * <p>适用情况：设备本身就已经离线了，开启离线告警配置30分钟，
     * 需要30分钟后去判断这辆车这30分钟内是否持续离线</p>
     */
    private Integer pushDelayStatus;

    /** 是否已经推送过告警 */
    private Boolean isPushed;

    /**
     * 推送时的设备状态
     * 
     * <p>状态说明：
     * <ul>
     * <li>离线告警：使用online状态</li>
     * <li>其他告警：使用runStatus + online的组合</li>
     * </ul>
     */
    private Integer pushStatus;

    /**
     * 配置创建时间
     */
    private String createTime;

    /**
     * 配置更新时间
     */
    private String updateTime;
} 