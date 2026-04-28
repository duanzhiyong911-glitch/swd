package com.swd.ljdw.function.pack.entity.pojo.simcard;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description sim卡订阅DTO
 * @Author ZCone
 * @Since 2023/7/21 14:25
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SimCardSubscribeDTO {

    @ApiModelProperty("登录名")
    private String loginName;

    @ApiModelProperty("业务订单号")
    private String busTradeNo;

    @ApiModelProperty("流水号")
    private String transactionId;

    @ApiModelProperty("iccid")
    private String iccid;

    @ApiModelProperty("订阅周期（天）")
    private Integer subscribeDay;

}
