package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 登录入参
 * @Author ZCone
 * @Since 2022/11/18 17:27
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class ToClientLoginDto {

    @ApiModelProperty(value = "登录名")
    private String name;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "秒")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "语言")
    private String lang;

    @ApiModelProperty(value = "是否是国际版（0.否，1.是），默认值：否")
    private Integer abroad = 0;


}
