package com.swd.ljdw.function.pack.entity.dto.order;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@ApiModel("订单计算金额入参")
public class SaasOrderCalcAmountDTO {

    @ApiModelProperty("车辆批次id")
    private Long carBatchId;
    @ApiModelProperty(value = "操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费） 4.版本升级 5.SIM卡续费")
    private Integer operateType;
    @ApiModelProperty("版本代理价")
    private BigDecimal agentPrice;
    @ApiModelProperty("是否续费sim卡：1.是 0.否")
    private Integer renewSimCard;

}
