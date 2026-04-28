package com.swd.ljdw.function.pack.entity.pojo.simcard;

import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Description C端订单sim卡
 * @Author ZCone
 * @Since 2023/7/24 16:56
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("t_order_sim_card")
public class ClientOrderSimCardDTO {

    @ApiModelProperty("业务订单号")
    private String busTradeNo;

    @ApiModelProperty("支付id")
    private String payId;

    @ApiModelProperty("iccid")
    private String iccid;

    @ApiModelProperty("订购时长")
    private Integer subscribeTime;

    @ApiModelProperty("是否已订购：0.否 1.是")
    private Integer subscribed;

    @ApiModelProperty("流水号")
    private String tradeNo;

}
