package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author zcone
 */
@Data
public class SaasProfitCalcAmountAndOrderIdVO {

    @ApiModelProperty(value = "分账详单金额")
    private BigDecimal calcAmount;

    @ApiModelProperty(value = "订单id")
    private Long orderId;

}
