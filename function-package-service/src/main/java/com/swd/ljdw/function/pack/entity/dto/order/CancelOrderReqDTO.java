package com.swd.ljdw.function.pack.entity.dto.order;

import com.swd.ljdw.commons.pojo.business.PageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "取消订单")
public class CancelOrderReqDTO {

    @ApiModelProperty(value = "订单ID")
    private Long orderId;


    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

}
