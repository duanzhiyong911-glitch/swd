package com.swd.ljdw.device.entity.dto.res;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/27
 */
@Data
@ApiModel("设备基础信息实体")
public class CarBriefInfoResDto {
    @ApiModelProperty("设备id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long carId;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("所属客户")
    private String userName;
    @ApiModelProperty("企业ID")
    private Long entId;
    @ApiModelProperty("imei")
    private String imei;
}
