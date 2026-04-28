package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class BindPhoneNumberDto {
    @ApiModelProperty(value = "微信unionid或苹果的sub")
    private String unionid;
    @ApiModelProperty(value = "手机号")
    private String phoneNumber;
    @ApiModelProperty(value = "验证码")
    private String verificationCode;
    @ApiModelProperty(value = "uuid")
    private String uuid;
    @ApiModelProperty(value = "语言")
    private String lang;
    @ApiModelProperty(value = "相对UTC时间秒数")
    private Integer timeZoneSecond;
}
