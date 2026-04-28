package com.swd.ljdw.function.pack.entity.vo.payment;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "saas-支付返参")
public class BasePaymentVO {

    @ApiModelProperty("平台支付商户号")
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

    @ApiModelProperty("续费的设备列表")
    private List<CarBatchRenewVO> carBatchRenewVOList;


}