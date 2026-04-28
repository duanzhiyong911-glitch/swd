package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RemoteDeviceSaveDto {

    @ApiModelProperty("手机号码")
    private String phone;

    @ApiModelProperty("用户id")
    private Long userId;

    @ApiModelProperty("imei号")
    private String imei;

}
