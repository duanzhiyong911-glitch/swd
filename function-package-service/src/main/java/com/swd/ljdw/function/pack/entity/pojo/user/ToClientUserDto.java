package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description C端手机用户入参
 * @Author ZCone
 * @Since 2023/1/13 11:33
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "用户入参")
public class ToClientUserDto extends ToClientSmsDto {

    @ApiModelProperty(value = "新密码")
    private String newPassword;

    @ApiModelProperty(value = "验证码")
    private String verificationCode;

    @ApiModelProperty(value = "邮箱")
    private String email;

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "昵称")
    private String name;

}
