package com.swd.ljdw.function.pack.entity.vo.order;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@ApiModel("订单预览车辆返参")
public class SaasOrderPreviewCarVO {

    @ApiModelProperty("imei号")
    private String imei;
    @ApiModelProperty("设备名称")
    private String machineName;
    @ApiModelProperty("版本周期代理价")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal agentPrice;
    @ApiModelProperty("iccid")
    private String iccid;
    @ApiModelProperty("sim卡续费金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal simCardRenewAmount;

}
