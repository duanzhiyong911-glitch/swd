package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 发送短信入参
 * @Author ZCone
 * @Since 2023/1/12 22:34
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "短信验证码通用入参")
public class ToClientSmsDto {

    @ApiModelProperty(value = "uuid")
    private String uuid;

    @ApiModelProperty(value = "手机号码")
    private String phone;
}
