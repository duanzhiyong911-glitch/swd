package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="WithdrawalsDetailUpdateDTO", description="提现明细表更新DTO")
public class WithdrawalsDetailUpdateDTO {
    /**
     * 提现主键id
     */
    @ApiModelProperty(value = "提现主键id")
    private Long id;

    /**
     * 状态(0提现中，1提现成功，2提现失败，3退汇）
     */
    @ApiModelProperty(value = "状态(0提现中，1提现成功，2提现失败，3退汇, 4不退汇)")
    private Integer status;

    @ApiModelProperty(value = "审核账号id（企业提现线下审核）", hidden = true)
    private Long reviewAccountId;

    /**
     * 提现时间（打款时间）
     */
    @ApiModelProperty(value = "提现时间（打款时间）", hidden = true)
    private Date withdrawalsTime;

    @ApiModelProperty(value = "退汇时间", hidden = true)
    private Date returnRemittanceTime;

    /**
     * 提现成功回单（状态为1提现成功使用）
     */
    @ApiModelProperty(value = "提现成功回单（状态为1提现成功使用，个人提现没有回单）")
    private String withdrawalsSuccessReceiptUrl;


    /**
     * 打款失败原因（状态为2提现失败使用）
     */
    @ApiModelProperty(value = "打款失败原因（状态为2提现失败使用）")
    private String withdrawalsFailureReason;

    /**
     * 退汇原因（状态为3退汇使用）
     */
    @ApiModelProperty(value = "退汇原因（状态为3退汇使用）")
    private String returnRemittanceReason;

    /**
     * 打款失败备注
     */
    @ApiModelProperty(value = "打款失败备注")
    private String remarks;
}
