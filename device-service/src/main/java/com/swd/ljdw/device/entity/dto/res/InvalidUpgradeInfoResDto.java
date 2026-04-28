package com.swd.ljdw.device.entity.dto.res;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author LSY
 * @since 2024/3/12
 */
@Data
@ApiModel("无效升级设备信息")
public class InvalidUpgradeInfoResDto {
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("错误码")
    private Integer code;
    @ApiModelProperty("错误原因")
    private String msg;
}
