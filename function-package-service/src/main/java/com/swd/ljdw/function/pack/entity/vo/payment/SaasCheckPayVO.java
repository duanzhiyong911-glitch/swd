package com.swd.ljdw.function.pack.entity.vo.payment;

import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@Builder
public class SaasCheckPayVO {

    @ApiModelProperty("是否支付：1.是 0.否")
    private Integer isPay;

}
