package com.swd.ljdw.function.pack.entity.pojo.pay;

import com.baomidou.mybatisplus.annotation.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @ClassName ClientPayment
 * @Author wuyz
 * @Date 2022/11/17 13:48
 **/
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("client_payment")
public class ClientPayment {

    /**
     *支付id
     */
    @TableId(value = "pay_id",type = IdType.ASSIGN_ID)
    private Long payId;
    /**
     *平台支付订单号
     */
    @TableField("out_trade_no")
    private String outTradeNo;
    /**
     *平台支付流水号
     */
    @TableField("trade_no")
    private String tradeNo;
    /**
     *支付方式：1.微信 2.支付宝 3.stripe国际支付 4.平台余额
     */
    @TableField("type")
    private Integer type;
    /**
     *支付金额
     */
    @TableField("amount")
    private BigDecimal amount;
    /**
     *支付状态：0.未支付 1.已支付 2.待支付 3.支付失败
     */
    @TableField("status")
    private Integer status;
    /**
     *支付时间
     */
    @TableField("pay_time")
    private Date payTime;
    /**
     *创建时间
     */
    @TableField(value = "create_time",fill = FieldFill.INSERT)
    private Date createTime;
    /**
     *更新时间
     */
    @TableField(value = "update_time",fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}
