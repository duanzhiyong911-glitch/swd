package com.swd.ljdw.function.pack.entity.pojo.pay.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @ClassName PayVO
 * @Author wuyz
 * @Date 2022/11/19 15:56
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PayVO {

    @ApiModelProperty("商户订单号")
    private String outTradeNo;

    @ApiModelProperty("预支付id")
    private String prepayId;

    @ApiModelProperty("签名")
    private String sign;

    @ApiModelProperty("商户号")
    private String partnerId;

    @ApiModelProperty("package")
    private String packageStr;

    @ApiModelProperty("随机字符串")
    private String nonceStr;

    @ApiModelProperty("时间戳")
    private String timeStamp;

    @ApiModelProperty("appId")
    private String appId;

    @ApiModelProperty("qrUrl")
    private String qrUrl;

}
