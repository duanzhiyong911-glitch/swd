package com.swd.ljdw.function.pack.entity.dto.payment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class SaasCheckPayDTO {

    @ApiModelProperty("业务订单号")
    private String busTradeNo;

}
