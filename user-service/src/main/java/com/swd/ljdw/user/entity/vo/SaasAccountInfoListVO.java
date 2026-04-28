package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
@ApiModel(value = "账户信息列表返参")
public class SaasAccountInfoListVO extends SaasAccountBalanceVO {

    @ApiModelProperty(value = "账户名称")
    private String name;

    @ApiModelProperty(value = "企业id")
    @JsonSerialize(using = ToStringSerializer.class)
    private Long entId;

    @ApiModelProperty(value = "币种：CNY,USD")
    private String currency;

}
