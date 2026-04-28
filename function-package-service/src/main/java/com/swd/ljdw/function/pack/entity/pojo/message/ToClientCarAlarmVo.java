package com.swd.ljdw.function.pack.entity.pojo.message;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端APP-获取车辆未读告警 返参
 * @Author ldy
 * @Since 2022/11/24 19:01
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientCarAlarmVo {

    /** 告警id */
    @ApiModelProperty(value = "告警id")
    private String alarmId;
    /** 用户类型 */
    @ApiModelProperty(value = "用户类型")
    private Integer userType;
    /** 用户id */
    @ApiModelProperty(value = "用户id")
    private Long userId;
    /** 车辆id */
    @ApiModelProperty(value = "车辆id")
    private Long carId;
    /** 设备名称 */
    @ApiModelProperty(value = "设备名称")
    private String machineName;
    /** 告警类型 */
    @ApiModelProperty(value = "告警类型")
    private Integer alarmType;
    /** 告警时间 */
    @ApiModelProperty(value = "告警时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String alarmTime;
    /** 定位时间 */
    @ApiModelProperty(value = "定位时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String pointTime;
    /** 速度 */
    @ApiModelProperty(value = "速度 ")
    private Integer speed;
    /** 方向 */
    @ApiModelProperty(value = "方向")
    private Integer dir;
    /** 定位方式 */
    @ApiModelProperty(value = "定位方式")
    private Integer pointType;
    /** 经度 */
    @ApiModelProperty(value = "经度")
    private Double lon;
    /** 纬度 */
    @ApiModelProperty(value = "纬度")
    private Double lat;
    /** 校准经度 */
    @ApiModelProperty(value = "校准经度")
    private Double lonC;
    /** 校准纬度 */
    @ApiModelProperty(value = "校准纬度")
    private Double latC;
    /** 是否已经读 */
    @ApiModelProperty(value = "是否已经读")
    private Boolean isRead;
    /** 是否是新消息 */
    @ApiModelProperty(value = "是否是新消息")
    private Boolean isNew;
    /** 备注 */
    @ApiModelProperty(value = "备注")
    private String remark;

    /** 所属客户 */
    @ApiModelProperty(value = "所属客户")
    private String userName;
}
