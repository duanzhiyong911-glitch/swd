package com.swd.ljdw.device.entity.dto;

import com.swd.ljdw.device.entity.pojo.vo.ToClientCarStatusVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 车辆列表
 * @Author ZCone
 * @Since 2023/1/17 14:52
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientTreeCar implements Comparable<ToClientTreeCar> {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "车辆imei")
    private String imei;

    @ApiModelProperty(value = "用户id")
    private Long userId;//

    @ApiModelProperty(value = "车牌号")
    private String carNO;//

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "设备类型")
    private Integer machineType;

    @ApiModelProperty(value = "车辆类型")
    private Integer carType;//

    @ApiModelProperty(value = "激活时间")
    private String activeTime;

    @ApiModelProperty(value = "服务时间")
    private String serviceTime;

    @ApiModelProperty(value = "平台到期时间")
    private String platformTime;

    @ApiModelProperty(value = "车辆状态")
    private String serviceState;

    @ApiModelProperty(value = "是否是无线")
    private Boolean wireless;//

    @ApiModelProperty(value = "车辆状态")
    private ToClientCarStatusVo carStatusVo;

    @ApiModelProperty(value = "是否绑定电子围栏")
    private Boolean boundFence;//

    @ApiModelProperty(value = "是否激活")
    private Integer status;//

    @ApiModelProperty(value = "C端服务状态：1.服务激活（付费） 2.服务未激活（已激活未付费）")
    private Integer serviceStatus;

    @ApiModelProperty(value = "C端服务到期时间", example = "yyyy-MM-dd HH:mm:ss UTC")
    private String expTime;

    @ApiModelProperty(value = "是否到期：1.是 0.否")
    private Integer expired;

    @Override
    public int compareTo(ToClientTreeCar carStatusListVo) {
        if (this.getCarStatusVo() != null && carStatusListVo.getCarStatusVo() != null) {
            if (this.getCarStatusVo().getOnline() == 1 && carStatusListVo.getCarStatusVo().getOnline() == 1) {
                return this.getCarStatusVo().getSpeed().compareTo(carStatusListVo.getCarStatusVo().getSpeed());
            } else {
                return this.getCarStatusVo().getOnline().compareTo(carStatusListVo.getCarStatusVo().getOnline());
            }
        } else if (this.getCarStatusVo() != null && carStatusListVo.getCarStatusVo() == null) {
            return 1;
        } else if (this.getCarStatusVo() == null && carStatusListVo.getCarStatusVo() == null) {
            return 0;
        }

        return -1;
    }
}
