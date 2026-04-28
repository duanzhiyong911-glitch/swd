package com.swd.ljdw.user.entity.dto;

import com.swd.ljdw.commons.pojo.business.TimeRangePageDto;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "分账明细查询入参")
public class SaasProfitSharingDetailQueryDTO extends TimeRangePageDto {

    @ApiModelProperty(value = "分账订单编号")
    private String profitNo;

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "币种")
    private String currency;

    @ApiModelProperty(value = "状态：0.冻结中 1.已解冻 2.解冻失败")
    private Integer status;

    @ApiModelProperty(value = "业务订单号")
    private String busTradeNo;

}
