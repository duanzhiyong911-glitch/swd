package com.swd.ljdw.device.entity.fleet;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class FleetExpiredCarInfoListDto {

    @ApiModelProperty("carId")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;

    @ApiModelProperty("设备名称")
    private String machineName;

    @ApiModelProperty("imei")
    private String imei;

    @ApiModelProperty("过期时间")
    private String customExpireTime;

    @ApiModelProperty("过期天数（天）")
    private Integer serviceDay;


}
