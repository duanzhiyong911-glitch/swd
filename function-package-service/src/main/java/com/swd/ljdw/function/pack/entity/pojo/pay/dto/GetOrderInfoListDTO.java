package com.swd.ljdw.function.pack.entity.pojo.pay.dto;

import com.swd.ljdw.commons.pojo.CommonBaseReq;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName GetOrderInfoListDTO
 * @Author wuyz
 * @Date 2022/11/23 10:51
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class GetOrderInfoListDTO extends CommonBaseReq {

    @ApiModelProperty("订单状态 0.全部 1.已完成 2.待支付 3.已取消")
    private Integer orderStatus;

    @ApiModelProperty("订单号")
    private String busTradeNo;
}
