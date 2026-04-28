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
@ApiModel("订单计算金额返参")
public class SaasOrderCalcAmountVO {

    @ApiModelProperty("订单总额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalAmount;
    @ApiModelProperty("sim卡续费总额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal renewSimCardAmount;

}
