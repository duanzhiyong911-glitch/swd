package com.swd.ljdw.user.entity.pojo.profit;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;

/**
 * 展示对象
 *
 * @author : hugc
 * @since 2023-01-26
 * @version 1.0
 */
@Data
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="AccountInoutDetailVO展示对象", description="")
public class AccountInoutDetailVO implements Serializable {

    /**
    * 序列化版本 UID.
    */
    private static final long serialVersionUID=1L;

    /**
     * 收支金额
     */
    @ApiModelProperty(value = "序号")
    private Integer no;

    /**
     * 收支金额
     */
    @ApiModelProperty(value = "收支金额")
    private String amount;

    /**
     * 收入类型，0：收入，1：支出
     */
    @ApiModelProperty(value = "收入类型，收入/支出")
    private String inOutTypeStr;

    /**
     * 交易类型：可用账户：0 收入-分账；1 支出-提现 2：线下分账，3：线下提现 4 支出-提现手续费 5 收入-退汇 6 收入-手续费 7 支出-线下分账
     */
    @ApiModelProperty(value = "交易类型：可用账户：0 收入-分账；1 支出-提现；2 收入-线下分账；3 支出-线下提现；4 支出-提现手续费；" +
            "5 收入-退汇；6 收入-提现手续费；7 支出-线下分账；8 收入-提现到账；9 收入-套餐赠送；20 支出-套餐赠送")
    private Integer tradeType;

    private String tradeTypeStr;

    /**
     * 账号余额
     */
    @ApiModelProperty(value = "账号余额")
    private String balance;

    /**
     * 分账收益id
     */
    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

    /**
     * 创建时间
     */
    @ApiModelProperty(value = "创建时间")
    private String createTime;

}
