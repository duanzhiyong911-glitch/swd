package com.swd.ljdw.user.entity.pojo.cocr;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode(callSuper = false)
@ApiModel(value="SendEmailDTO", description="发送邮箱验证码入参")
public class SendEmailDTO implements Serializable {
    /**
     * 序列化版本 UID.
     */
    private static final long serialVersionUID=1L;

    /**
     * 32位随机码，由前端或app调用接口时生成
     */
    @ApiModelProperty(value = "32位随机码，由前端或app调用接口时生成。每次发验证码uuid要不同。" +
            "需要用到验证码的接口的uuid要跟发验证码时的uuid相同，例如发验证码时uuid是123，调用注册接口时uuid也要传123")
    private String uuid;

    /**
     * 邮箱
     */
    @ApiModelProperty(value = "邮箱")
    private String email;

}
