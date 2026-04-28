package com.swd.ljdw.user.entity.vo;

import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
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
public class SaasAccountInoutDetailBalanceVO {

    @ApiModelProperty(value = "账号余额")
    @JsonSerialize(using = ToStringSerializer.class)
    private BigDecimal balance;

    @ApiModelProperty(value = "账号余额文本")
    private String balanceStr;

}
