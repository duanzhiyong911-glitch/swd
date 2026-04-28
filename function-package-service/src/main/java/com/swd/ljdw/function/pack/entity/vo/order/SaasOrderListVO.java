package com.swd.ljdw.function.pack.entity.vo.order;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
public class SaasOrderListVO {

    @ApiModelProperty("订单id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long orderId;

    @ApiModelProperty("业务订单号")
    private String busTradeNo;

    @ApiModelProperty("支付者关联组织id")
    private Long payUserId;

    @ApiModelProperty("支付者关联组织名称")
    private String payUserName;

    @ApiModelProperty("支付者关联组织的上级组织id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long payParentId;

    @ApiModelProperty("支付者关联组织的上级组织名称")
    private String payParentName;
    
    @ApiModelProperty("支付者关联组织的上级组织id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long targetEntId;
    
    @ApiModelProperty("支付者关联组织的上级组织名称")
    private String targetEntName;
    
    @ApiModelProperty("操作类型：1.设备导入 2.版本续订 3.版本续订（含SIM卡续费） 4.版本升级 5.SIM卡续费")
    private Integer operateType;

    @ApiModelProperty("订单金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal orderAmount;

    @ApiModelProperty("订单状态：1.已完成 2.待支付 3.已关闭 4.已支付")
    private Integer orderStatus;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty("支付类型：0.免支付 1.微信 2.支付宝 3.stripe 4.账户余额 5.paypal")
    private Integer payType;

    @ApiModelProperty("支付类型：0.—年导入点 1.终生导入点 2.年卡 3.终生卡")
    private Integer cardPayType;

    @ApiModelProperty("流水号")
    private String tradeNo;
    
    @ApiModelProperty("是否终身: 1.是 0.否")
    private Integer lifetime;

}
