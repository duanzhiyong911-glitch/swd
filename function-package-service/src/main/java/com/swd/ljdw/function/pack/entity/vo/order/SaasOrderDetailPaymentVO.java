package com.swd.ljdw.function.pack.entity.vo.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel("订单详情关联支付返参")
public class SaasOrderDetailPaymentVO {

    @ApiModelProperty("支付id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payId;

    @ApiModelProperty("支付类型：0.免支付 1.微信 2.支付宝 3.stripe 4.账户余额 5.paypal")
    private Integer payType;

    @ApiModelProperty("流水号")
    private String tradeNo;

    @ApiModelProperty("支付时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String payTime;

}
