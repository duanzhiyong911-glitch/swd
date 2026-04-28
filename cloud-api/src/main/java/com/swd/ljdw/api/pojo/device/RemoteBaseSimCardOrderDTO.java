package com.swd.ljdw.api.pojo.device;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("sim卡订单入参")
public class RemoteBaseSimCardOrderDTO {

    @ApiModelProperty(value = "SIM卡续费所需imei")
    private String imei;

    @ApiModelProperty(value = "SIM卡续费所需iccid")
    private String iccid;

}
