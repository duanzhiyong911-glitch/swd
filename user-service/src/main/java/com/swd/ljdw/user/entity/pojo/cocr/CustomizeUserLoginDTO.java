package com.swd.ljdw.user.entity.pojo.cocr;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhangqin
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class CustomizeUserLoginDTO {
    @ApiModelProperty(value = "登录名")
    private String name;

    @ApiModelProperty(value = "密码")
    private String password;

    @ApiModelProperty(value = "相对UTC时间毫秒数")
    private Integer timeZoneSecond;

    @ApiModelProperty(value = "语言")
    private String lang;
}
