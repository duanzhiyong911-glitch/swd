package com.swd.ljdw.function.pack.entity.vo.order;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("SIM卡费用返参")
public class SaasSimCardCalcAmountVO {

    @ApiModelProperty("SIM卡费用")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal simCardAmount;

}
