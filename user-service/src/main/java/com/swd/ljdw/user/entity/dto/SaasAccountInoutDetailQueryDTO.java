package com.swd.ljdw.user.entity.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户收入明细表查询入参")
public class SaasAccountInoutDetailQueryDTO extends TimeRangePageDto {

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty("账户类型：1.冻结账户 2.可用账户")
    private Integer accountType;

    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

    @ApiModelProperty(value = "收入类型")
    private Integer inoutType;

    @ApiModelProperty(value = "交易类型，0:收入-分账,1:提支出-提现,2:收入-线下分账,3:支出-线下提现,4:支出-提现手续费,5:收入-退汇,6:收入-提现手续费," +
            "7:支出-线下分账,8:收入-提现到账,9:收入-套餐赠送,10:收入-提现冻结,11:收入-提现手续费冻结,12:支出-提现到账解冻,13:支出-提现失败解冻," +
            "14:支出-提现到账手续费解冻,15:支出-提现失败手续费解冻,16:收入-分账冻结,17:支出-分账解冻,18:收入-冻结补差额(税),19:支出-解冻补差额(税)," +
            "20:支出-套餐赠送,21:收入-补差额(税),22:支出-补差额(税),23:支出-设备导入,24:支出-版本续订,25:支出-版本续订（含SIM卡续费）,26:支出-版本升级,27:支出-SIM卡续费," +
            "28:收入-余额充值")
    private Integer tradeType;

    @ApiModelProperty("币种")
    private String currency;

}