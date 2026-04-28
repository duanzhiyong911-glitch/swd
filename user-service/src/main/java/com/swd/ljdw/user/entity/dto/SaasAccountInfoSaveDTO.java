package com.swd.ljdw.user.entity.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户信息表新增入参")
public class SaasAccountInfoSaveDTO {

    @ApiModelProperty(value = "账户名称")
    private String accountName;

    @ApiModelProperty(value = "企业id")
    private Long entId;

    @ApiModelProperty(value = "账号金额")
    private BigDecimal balance;

    @ApiModelProperty(value = "币种：CNY,USD")
    private String currency;

    @ApiModelProperty(value = "是否可用状态：1.可用 0.不可用")
    private Integer status;

    @ApiModelProperty(value = "账户类型：1.冻结账户 2.可用账户")
    private Integer accountType;

}
