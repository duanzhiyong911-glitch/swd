package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户收入明细表返参")
public class SaasAccountInoutDetailVO {

    @ApiModelProperty(value = "主键，收支明细id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    @ApiModelProperty(value = "账户id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long accountId;

    @ApiModelProperty(value = "账户名称")
    private String accountName;

    @ApiModelProperty(value = "业务订单号")
    @JsonSerialize(using = ToStringSerializer.class)
    private String busTradeNo;

    @ApiModelProperty(value = "收入类型")
    private Integer inOutType;

    @ApiModelProperty(value = "收入类型文本")
    private String inoutTypeStr;

    @ApiModelProperty(value = "交易类型")
    private Integer tradeType;

    @ApiModelProperty(value = "交易类型文本")
    private String tradeTypeStr;

    @ApiModelProperty(value = "收支金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal amount;

    @ApiModelProperty(value = "收支金额文本")
    private String amountStr;

    @ApiModelProperty(value = "账号余额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal balance;

    @ApiModelProperty(value = "账号余额文本")
    private String balanceStr;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    @ApiModelProperty(value = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

}
