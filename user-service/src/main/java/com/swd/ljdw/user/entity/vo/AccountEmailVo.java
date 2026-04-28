package com.swd.ljdw.user.entity.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author zcone
 */
@Data
public class AccountEmailVo {

    @ApiModelProperty("用户名或者imei号")
    private String userNameOrImei;

    @ApiModelProperty("企业邮箱")
    private String entEmail;

    @ApiModelProperty("企业邮箱（敏感处理）")
    private String entEmailSensitive;

}
