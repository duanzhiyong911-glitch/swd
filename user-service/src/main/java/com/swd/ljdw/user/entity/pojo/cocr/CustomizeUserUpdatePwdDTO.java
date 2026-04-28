package com.swd.ljdw.user.entity.pojo.cocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.*;


/**
 * @author zhangqin
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomizeUserUpdatePwdDTO {

    @ApiModelProperty(value = "登录名")
    private String username;

    @ApiModelProperty(value = "旧密码")
    private String oldPassword;

    @ApiModelProperty(value = "新密码")
    private String newPassword;
}