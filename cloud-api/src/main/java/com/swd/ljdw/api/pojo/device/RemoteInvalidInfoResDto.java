package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * @Description InvalidInfoResDto
 * @Author wangyi
 * @Date 2024-11-27
 */
@Data
@Accessors(chain = true)
@ApiModel("无效设备信息")
public class RemoteInvalidInfoResDto {
    @ApiModelProperty("imei")
    private String imei;
    @ApiModelProperty("错误码")
    private Integer code;
    @ApiModelProperty("错误原因")
    private String msg;
}
