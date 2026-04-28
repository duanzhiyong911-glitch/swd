package com.swd.ljdw.function.pack.entity.pojo.pay;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Description stripe支付明细
 * @Author ZCone
 * @Since 2023/7/26 17:37
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName(value = "client_stripe_detail")
public class ClientStripeDetail {

    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField(value = "outTradeNo")
    private String outTradeNo;

    @TableField(value = "stripeTradeNo")
    private String stripeTradeNo;

    @TableField(value = "stripeAmount")
    private BigDecimal stripeAmount;

    @TableField(value = "stripeRealAmount")
    private BigDecimal stripeRealAmount;

    @TableField(value = "stripeCharge")
    private BigDecimal stripeCharge;

    @TableField(value = "createTime", fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(value = "updateTime", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
