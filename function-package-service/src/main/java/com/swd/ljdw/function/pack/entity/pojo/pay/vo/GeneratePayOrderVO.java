package com.swd.ljdw.function.pack.entity.pojo.pay.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName GeneratePayOrderVO
 * @Author wuyz
 * @Date 2022/12/2 14:21
 **/
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class GeneratePayOrderVO {

    @ApiModelProperty("业务订单号")
    private String busTradeNo;
}
