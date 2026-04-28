package com.swd.ljdw.user.entity.pojo.profit;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author zhangqin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="WithdrawalsDetailQueryDTO", description = "提现明细查询参数DTO")
public class WithdrawalsDetailQueryDTO {

    @ApiModelProperty(value = "页码，默认1", example = "1", required = false)
    private Integer pageNo = 1;

    @ApiModelProperty(value = "行数，默认10", example = "10", required = false)
    private Integer pageSize = 10;

    @ApiModelProperty(value = "偏移量", hidden = true)
    private Integer offset;

    @ApiModelProperty(value = "开始日期", required = false)
    private String startTime;

    @ApiModelProperty(value = "结束日期", required = false)
    private String endTime;

    @ApiModelProperty(value = "状态(0提现中，1提现成功，2提现失败，3退汇）", required = false)
    private List<Integer> status;

    @ApiModelProperty(value = "类型（1企业账号，2个人账号），提现审核类型只有企业账户", required = false)
    private Integer type;

    @ApiModelProperty(value = "业务订单号", required = false)
    private String busTradeNo;

    @ApiModelProperty(value = "币种（人民币：CNY，美元：USD），默认人民币", required = false)
    private String currency;

    @ApiModelProperty(value = "服务商id")
    private Long serviceProviderId;

    @ApiModelProperty(value = "可用账户id", required = false, hidden = true)
    private Long accountId;

    @ApiModelProperty(value = "审核状态（0.审核中，1.审核完成）", required = false, hidden = true)
    private Integer reviewType;
}

