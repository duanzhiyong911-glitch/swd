package com.swd.ljdw.device.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AccessLevel;
import lombok.Data;
import lombok.Setter;

import java.util.Objects;

/**
 * 车辆
 *
 * @author saiuna
 * @Date: 2020/11/17  14:10
 */
@Data
@ApiModel("设备基础信息响应实体")
public class CarBaseResDto {
    /**
     * 车辆id
     */
    @ApiModelProperty("车辆id")
    private Long carId;
    /**
     * 到期时间
     */
    @ApiModelProperty("到期时间")
    private String serviceTime;

    @ApiModelProperty("用户到期时间")
    private String customExpireTime;

    /**
     * 设备名称
     */
    @ApiModelProperty("设备名称")
    private String machineName;

    /**
     * imei
     */
    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("过期天数")
    private Long expireDay;

    @ApiModelProperty("是否是用户到期类型")
    @Setter(AccessLevel.NONE)
    private Boolean customExpire;

    public Boolean getCustomExpire() {
        return !Objects.equals(customExpireTime, serviceTime);
    }
}
