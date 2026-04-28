package com.swd.ljdw.user.entity.pojo.cocr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 注册、忘记密码dto
 * @author zhangqin
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="CustomizeUserRegisterDTO", description="定制用户表注册DTO")
public class CustomizeUserRegisterDTO extends SendEmailDTO implements Serializable {
    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    @ApiModelProperty(value = "验证码")
    private String verificationCode;

    @ApiModelProperty(value = "密码")
    private String password;
}
