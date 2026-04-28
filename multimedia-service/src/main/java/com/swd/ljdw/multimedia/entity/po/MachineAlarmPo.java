package com.swd.ljdw.multimedia.entity.po;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * 设备告警
 *
 * @author Leon
 * 2017年10月25日 下午7:43:43
 */
@Data
public class MachineAlarmPo {

    @ApiModelProperty(value = "车辆Id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;

    @ApiModelProperty(value = "告警时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date alarmTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date pointTime;

    @ApiModelProperty(value = "速度")
    private Integer speed;

    @ApiModelProperty(value = "方向")
    private Integer dir;

    @ApiModelProperty(value = "定位方式")
    private Integer pointType;

    @ApiModelProperty(value = "经度")
    private Double lon;

    @ApiModelProperty(value = "纬度")
    private Double lat;

    @ApiModelProperty(value = "备注")
    private String remark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date staTime;

    @ApiModelProperty(value = "附件批次id")
    private String attachmentBatchId;

    @ApiModelProperty(value = "状态;0:未删除;1:已删除")
    private Integer status;
}
