package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author lrk
 * @date 2025/10/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeviceRenewalDto {

    @ApiModelProperty("设备Id")
    private String carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("设备号")
    private String imei;

    @ApiModelProperty("所属客户")
    private String userName;

    @ApiModelProperty("车牌号")
    private String carNO;

    @ApiModelProperty("设备型号")
    private String machineTypeName;

    @ApiModelProperty("服务版本")
    private String serviceVer;

    @ApiModelProperty("过期天数")
    private Integer expireDay;

    @ApiModelProperty("过期类型")
    private Integer expireType;

    @ApiModelProperty("平台到期时间")
    private String serviceTime;

    @ApiModelProperty("用户到期时间")
    private String customExpireTime;

}
