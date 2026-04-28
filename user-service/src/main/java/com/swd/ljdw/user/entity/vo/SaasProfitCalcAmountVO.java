package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
public class SaasProfitCalcAmountVO {

    @ApiModelProperty(value = "分账详单合计总额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal calcAmount;

    @ApiModelProperty(value = "分账详单合计总额文本")
    private String calcAmountStr;

}
