package com.swd.ljdw.function.pack.entity.pojo.user;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @Description 发送邮箱入参
 * @Author zhangqin
 * @Since 2023年7月24日
 */
@Data
@ToString
@NoArgsConstructor
@AllArgsConstructor
@ApiModel(description = "邮箱验证码通用入参")
public class ToClientEmailDto {

    @ApiModelProperty(value = "uuid")
    private String uuid;

    @ApiModelProperty(value = "邮箱")
    private String email;
}
