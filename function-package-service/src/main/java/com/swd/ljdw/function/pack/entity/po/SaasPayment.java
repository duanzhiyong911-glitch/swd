package com.swd.ljdw.function.pack.entity.po;

import com.baomidou.mybatisplus.annotation.*;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@Builder
@ApiModel(value = "saas-支付")
@TableName(value = "t_saas_payment")
public class SaasPayment {

    @ApiModelProperty(value = "支付id")
    @TableId(value = "pay_id", type = IdType.ASSIGN_ID)
    private Long payId;

    @ApiModelProperty(value = "平台支付商户号")
    @TableField(value = "out_trade_no")
    private String outTradeNo;

    @ApiModelProperty(value = "平台支付流水号")
    @TableField(value = "trade_no")
    private String tradeNo;

    @ApiModelProperty(value = "支付方式")
    @TableField(value = "type")
    private Integer type;

    @ApiModelProperty(value = "支付金额")
    @TableField(value = "amount")
    private BigDecimal amount;

    @ApiModelProperty(value = "支付状态")
    @TableField(value = "status")
    private Integer status;

    @ApiModelProperty(value = "支付时间")
    @TableField(value = "pay_time")
    private Date payTime;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "create_time", fill = FieldFill.INSERT)
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "update_time", fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

}