package com.swd.ljdw.function.pack.entity.dto.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("sim卡订单入参")
public class BaseSimCardOrderDTO {

    @ApiModelProperty(value = "SIM卡续费所需imei")
    private String imei;

    @ApiModelProperty(value = "SIM卡续费所需iccid")
    private String iccid;

}
