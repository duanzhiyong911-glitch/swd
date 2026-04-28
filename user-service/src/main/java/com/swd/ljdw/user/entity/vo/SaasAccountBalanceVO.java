package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * @author zcone
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(value = "账户金额信息返参")
public class SaasAccountBalanceVO {

    @ApiModelProperty(value = "账号总额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal totalBalance;
    @ApiModelProperty(value = "可用余额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal availableBalance;
    @ApiModelProperty(value = "冻结金额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal freezeBalance;

}
