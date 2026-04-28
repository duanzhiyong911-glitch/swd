package com.swd.ljdw.api.pojo.alarm;

import com.alibaba.fastjson.annotation.JSONField;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.util.Date;

/**
 * @author lrk
 * @date 2025/5/22
 */
@Data
public class RemoteVideoMachineAlarmDto {

    /**
     * 告警id
     */
    @TableId(value = "alarm_id")
    private String alarmId;

    /**
     * 车辆id
     */
    @TableField(value = "car_id")
    private Long carId;

    /**
     * 告警类型
     */
    @TableField(value = "alarm_type")
    private Integer alarmType;

    /**
     * 告警时间
     */
    @TableField(value = "alarm_time")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date alarmTime;

    /**
     * 定位时间
     */
    @TableField(value = "point_time")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date pointTime;

    /**
     * 速度
     */
    @TableField(value = "speed")
    private Integer speed;

    /**
     * 方向
     */
    @TableField(value = "dir")
    private Integer dir;

    /**
     * 定位方式
     */
    @TableField(value = "point_type")
    private Integer pointType;

    /**
     * 经度
     */
    @TableField(value = "lon")
    private Double lon;

    /**
     * 纬度
     */
    @TableField(value = "lat")
    private Double lat;

    /**
     * 备注
     */
    @TableField(value = "remark")
    private String remark;

    /**
     * 附件id
     */
    @TableField(value = "attachment_batch_id")
    private String attachmentBatchId;

    /**
     * 处理状态，1:未处理；2:处理中；3:已解决
     */
    @TableField(value = "handle_status")
    private Integer handleStatus;

    /**
     * 处理时间，首次未解决时间
     */
    @TableField(value = "handle_time")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date handleTime;

}
