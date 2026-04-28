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
@ApiModel("订单详情关联车辆批次返参")
public class SaasOrderDetailCarBatchVO {

    @ApiModelProperty(value = "车辆id")
    private Long carId;

    @ApiModelProperty(value = "imei号")
    private String imei;

    @ApiModelProperty(value = "设备名称")
    private String machineName;

    @ApiModelProperty(value = "单台设备价格")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;

    @ApiModelProperty(value = "iccid")
    private String iccid;

    @ApiModelProperty(value = "单张sim卡续费价格")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal iccidRenewAmount;

}
