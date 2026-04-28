package com.swd.ljdw.function.pack.entity.pojo.userCarBound;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description 服务商解绑设备入参
 * @Author ZCone
 * @Since 2023/4/20 16:06
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ClientServiceProviderCarUnboundDto {

    @ApiModelProperty(value = "手机号码")
    private String clientUserName;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "服务商id（目前前端传进来的是B端用户id）")
    private Long serviceProviderId;

}
