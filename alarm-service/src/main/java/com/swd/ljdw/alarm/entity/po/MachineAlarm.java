package com.swd.ljdw.alarm.entity.po;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @author LSY
 * @since 2023/8/18
 */
@Data
public class MachineAlarm {
    /**
     * 车辆id
     */
    @ApiModelProperty(value = "车辆Id")
    private Long carId;
    /**
     * 告警类型
     */
    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;
    /**
     * 告警时间
     */
    @ApiModelProperty(value = "告警时间")
    private Date alarmTime;
    /**
     * 定位时间
     */
    @ApiModelProperty(value = "定位时间")
    private Date pointTime;
    /**
     * 速度
     */
    @ApiModelProperty(value = "速度")
    private Integer speed;
    /**
     * 方向
     */
    @ApiModelProperty(value = "方向")
    private Integer dir;
    /**
     * 定位方式
     */
    @ApiModelProperty(value = "定位方式")
    private Integer pointType;
    /**
     * 经度
     */
    @ApiModelProperty(value = "经度")
    private Double lon;
    /**
     * 纬度
     */
    @ApiModelProperty(value = "纬度")
    private Double lat;
    /**
     * 备注
     */
    @ApiModelProperty(value = "备注")
    private String remark;

    private Date staTime;
    /**
     * 附件批次id
     */
    @ApiModelProperty(value = "附件批次id")
    private String attachmentBatchId;

    /**
     * 状态
     */
    @ApiModelProperty(value = "状态;0:未删除;1:已删除")
    private Integer status;
}

