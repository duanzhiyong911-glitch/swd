package com.swd.ljdw.user.entity.pojo.vo.elHalcon;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * @author ljy
 * 注册请求实体
 */
@Data
@ApiModel("注册请求实体")
public class RegisteredVo {
    /**
     * 邀请码
     */
    @ApiModelProperty(value = "邀请码", required = true)
    @NotNull
    @Size(min = 8, max = 16, message = "邀请码长度异常")
    private String invitationCode;
    /**
     * 邮箱地址
     */
    @ApiModelProperty(value = "邮箱地址", required = true)
    @NotNull
    @Pattern(regexp = "^[a-zA-Z0-9]+@[a-zA-Z0-9]+\\.[a-zA-Z]{2,}$",message = "邮箱格式不正确")
    private String emailUrl;
    /**
     * 验证码
     */
    @ApiModelProperty(value = "验证码", required = true)
    @NotBlank
    private String captcha;
    /**
     * 密码
     */
    @ApiModelProperty(value = "密码", required = true)
    @NotBlank
    @Size(min = 6, max = 20, message = "请输入6~20位密码")
    private String password;
    /**
     * 语言类型
     */
    @ApiModelProperty(value = "语言类型", required = true)
    @NotBlank
    private String lang;
}
